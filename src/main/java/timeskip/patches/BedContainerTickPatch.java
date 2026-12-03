package timeskip.patches;

import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.engine.network.server.Server;
import necesse.engine.network.server.ServerClient;
import necesse.inventory.container.BedContainer;
import net.bytebuddy.asm.Advice;
import timeskip.TimeSkipManager;

/**
 * Prevents BedContainer from automatically accelerating time to x20 or blacking out
 * the screen as soon as a player lies down, keeping the clock at normal 1x speed
 * while the player chooses a Time Skip option.
 */
@ModMethodPatch(target = BedContainer.class, name = "tick", arguments = {})
public class BedContainerTickPatch {

    @Advice.OnMethodEnter
    static void onEnter(@Advice.This BedContainer container) {
        handleBeforeTick(container);
    }

    public static void handleBeforeTick(BedContainer container) {
        if (container == null || container.getClient() == null) {
            return;
        }
        if (container.getClient().isServer()) {
            ServerClient sc = container.getClient().getServerClient();
            Server server = sc != null ? sc.getServer() : null;
            if (!TimeSkipManager.isFreeSleepActive(server)) {
                container.sleepTimer = 0;
                container.darknessTimer = 0;
                container.nextWakeUpTime = 0L;
            }
        } else {
            // Keep client screen clear (no automatic blackout) while choosing in bed
            container.darknessTimer = 0;
        }
    }
}
