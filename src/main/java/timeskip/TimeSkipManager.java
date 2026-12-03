package timeskip;

import necesse.engine.localization.message.LocalMessage;
import necesse.engine.network.packet.PacketChangeWorldTime;
import necesse.engine.network.packet.PacketChatMessage;
import necesse.engine.network.server.Server;
import necesse.engine.network.server.ServerClient;
import necesse.engine.world.WorldEntity;
import necesse.inventory.container.BedContainer;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Server-authoritative time-skip engine.
 * - Keeps world time at normal 1x speed while a player is lying in bed deciding.
 * - Allows a single player (even in multiplayer) to trigger Work Hour, Nightfall,
 *   Manual Hour, Skip Days (1-7), or Vanilla Free Sleep (x20).
 * - Advances targeted skips in smooth, ultra-fast stepped ticks (~1s per skip or ~0.5s/day)
 *   so lighting, crops, and raid transitions evaluate cleanly.
 * - Immediately cancels and wakes the initiator if a raid/event triggers preventSleep(),
 *   or if the initiator wakes up, dies, or disconnects.
 */
public class TimeSkipManager {

    public static final int MIN_SKIP_DAYS = 1;
    public static final int MAX_SKIP_DAYS = 7;

    private static final int SINGLE_SKIP_TICKS = 20; // ~1.0s at 20 TPS
    private static final int TICKS_PER_DAY_SKIP = 12; // ~0.6s per day for multi-day skips

    private static class ActiveSkip {
        final long initiatorAuth;
        final String initiatorName;
        final TimeSkipMode mode;
        long remainingMs;
        final long stepPerTickMs;

        ActiveSkip(long initiatorAuth, String initiatorName, TimeSkipMode mode, long totalMs, long stepPerTickMs) {
            this.initiatorAuth = initiatorAuth;
            this.initiatorName = initiatorName;
            this.mode = mode;
            this.remainingMs = totalMs;
            this.stepPerTickMs = Math.max(1000L, stepPerTickMs);
        }
    }

    private static final Map<Server, ActiveSkip> ACTIVE_SKIPS =
            Collections.synchronizedMap(new WeakHashMap<>());

    public static boolean isFreeSleepActive(Server server) {
        if (server == null) {
            return false;
        }
        ActiveSkip skip = ACTIVE_SKIPS.get(server);
        return skip != null && skip.mode == TimeSkipMode.FREE_SLEEP;
    }

    public static boolean isAnySkipActive(Server server) {
        return server != null && ACTIVE_SKIPS.containsKey(server);
    }

    public static boolean startSkip(Server server, ServerClient client, TimeSkipMode mode, int param) {
        if (server == null || client == null || mode == null || server.world == null || server.world.worldEntity == null) {
            return false;
        }
        if (!(client.getContainer() instanceof BedContainer)) {
            return false;
        }

        WorldEntity worldEntity = server.world.worldEntity;
        if (worldEntity.isSleepPrevented()) {
            client.sendChatMessage(new LocalMessage("timeskip", "msgprevented"));
            return false;
        }

        synchronized (ACTIVE_SKIPS) {
            ActiveSkip existing = ACTIVE_SKIPS.get(server);
            if (existing != null && existing.initiatorAuth != client.authentication) {
                client.sendChatMessage(new LocalMessage("timeskip", "msgalreadyactive", "player", existing.initiatorName));
                return false;
            }

            if (mode == TimeSkipMode.FREE_SLEEP) {
                ACTIVE_SKIPS.put(server, new ActiveSkip(client.authentication, client.getName(), TimeSkipMode.FREE_SLEEP, 0L, 0L));
                server.network.sendToAllClients(new PacketChatMessage(
                        new LocalMessage("timeskip", "msgstartedfree", "player", client.getName())
                ));
                return true;
            }

            long dayMaxMs = (long) worldEntity.getDayTimeMax() * 1000L;
            long deltaMs;
            int ticks;

            switch (mode) {
                case WORK_HOUR: {
                    // DayTime 0 is the exact start of MORNING (settlers wake up to work)
                    deltaMs = server.world.getTimeToNextTimeOfDay(0);
                    if (deltaMs < 15000L) {
                        deltaMs += dayMaxMs;
                    }
                    ticks = SINGLE_SKIP_TICKS;
                    server.network.sendToAllClients(new PacketChatMessage(
                            new LocalMessage("timeskip", "msgstarted", "player", client.getName(), "target", new LocalMessage("timeskip", "workhour"))
                    ));
                    break;
                }
                case NIGHT_HOUR: {
                    // Dynamic start of NIGHT respecting custom day/night world durations
                    int nightStartSec = worldEntity.getDayDuration() + worldEntity.getDayToNightDuration() + 2;
                    deltaMs = server.world.getTimeToNextTimeOfDay(nightStartSec);
                    if (deltaMs < 15000L) {
                        deltaMs += dayMaxMs;
                    }
                    ticks = SINGLE_SKIP_TICKS;
                    server.network.sendToAllClients(new PacketChatMessage(
                            new LocalMessage("timeskip", "msgstarted", "player", client.getName(), "target", new LocalMessage("timeskip", "nighthour"))
                    ));
                    break;
                }
                case MANUAL_HOUR: {
                    int hour = Math.max(0, Math.min(23, param));
                    int targetSec = Math.round(worldEntity.hourToDayTime((float) hour));
                    deltaMs = server.world.getTimeToNextTimeOfDay(targetSec);
                    if (deltaMs < 15000L) {
                        deltaMs += dayMaxMs;
                    }
                    ticks = SINGLE_SKIP_TICKS;
                    String hourLabel = String.format("%02d:00", hour);
                    server.network.sendToAllClients(new PacketChatMessage(
                            new LocalMessage("timeskip", "msgstarted", "player", client.getName(), "target", hourLabel)
                    ));
                    break;
                }
                case SKIP_DAYS: {
                    int days = Math.max(MIN_SKIP_DAYS, Math.min(MAX_SKIP_DAYS, param));
                    deltaMs = (long) days * dayMaxMs;
                    ticks = Math.max(SINGLE_SKIP_TICKS, days * TICKS_PER_DAY_SKIP);
                    server.network.sendToAllClients(new PacketChatMessage(
                            new LocalMessage("timeskip", "msgstarteddays", "player", client.getName(), "days", days)
                    ));
                    break;
                }
                default:
                    return false;
            }

            long stepPerTick = Math.max(1000L, (deltaMs + ticks - 1) / ticks);
            ACTIVE_SKIPS.put(server, new ActiveSkip(client.authentication, client.getName(), mode, deltaMs, stepPerTick));
            return true;
        }
    }

    public static void tickServer(WorldEntity worldEntity) {
        if (worldEntity == null || !worldEntity.isServer()) {
            return;
        }
        Server server = worldEntity.getServer();
        if (server == null) {
            return;
        }

        ActiveSkip active = ACTIVE_SKIPS.get(server);
        if (active == null) {
            return;
        }

        ServerClient initiator = server.getClientByAuth(active.initiatorAuth);
        if (initiator == null || initiator.isDead() || !(initiator.getContainer() instanceof BedContainer)) {
            ACTIVE_SKIPS.remove(server);
            return;
        }

        // Native raid / boss / world event sleep prevention interrupts immediately
        if (worldEntity.isSleepPrevented()) {
            ACTIVE_SKIPS.remove(server);
            server.network.sendToAllClients(new PacketChatMessage(new LocalMessage("timeskip", "msginterrupted")));
            initiator.closeContainer(true);
            return;
        }

        if (active.mode == TimeSkipMode.FREE_SLEEP) {
            worldEntity.keepSleeping();
            return;
        }

        long step = Math.min(active.remainingMs, active.stepPerTickMs);
        if (step > 0L) {
            worldEntity.addWorldTime(step);
            active.remainingMs -= step;
            server.network.sendToAllClients(new PacketChangeWorldTime(server));
        }

        if (active.remainingMs <= 0L) {
            ACTIVE_SKIPS.remove(server);
            server.network.sendToAllClients(new PacketChangeWorldTime(server));
            // Wake all players currently lying in beds now that target time has been reached
            server.streamClients().forEach(c -> {
                if (c != null && c.getContainer() instanceof BedContainer) {
                    c.closeContainer(true);
                }
            });
        }
    }

    public static void onBedContainerClosed(BedContainer container) {
        if (container == null || container.getClient() == null || !container.getClient().isServer()) {
            return;
        }
        ServerClient client = container.getClient().getServerClient();
        if (client == null || client.getServer() == null) {
            return;
        }
        Server server = client.getServer();
        synchronized (ACTIVE_SKIPS) {
            ActiveSkip active = ACTIVE_SKIPS.get(server);
            // Only the initiator waking up cancels the active skip (another player leaving a bed does not)
            if (active != null && active.initiatorAuth == client.authentication) {
                ACTIVE_SKIPS.remove(server);
            }
        }
    }
}
