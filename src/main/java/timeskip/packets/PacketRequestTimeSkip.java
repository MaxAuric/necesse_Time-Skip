package timeskip.packets;

import necesse.engine.network.NetworkPacket;
import necesse.engine.network.Packet;
import necesse.engine.network.PacketReader;
import necesse.engine.network.PacketWriter;
import necesse.engine.network.server.Server;
import necesse.engine.network.server.ServerClient;
import timeskip.TimeSkipManager;
import timeskip.TimeSkipMode;

/**
 * Sent from client to server when a player clicks one of the 4 modes
 * in the TimeSkipBedPanel while lying in a bed.
 */
public class PacketRequestTimeSkip extends Packet {

    public final int modeOrdinal;
    public final int param;

    public PacketRequestTimeSkip(byte[] data) {
        super(data);
        PacketReader reader = new PacketReader(this);
        this.modeOrdinal = reader.getNextInt();
        this.param = reader.getNextInt();
    }

    public PacketRequestTimeSkip(TimeSkipMode mode, int param) {
        this.modeOrdinal = mode != null ? mode.ordinal() : -1;
        this.param = param;

        PacketWriter writer = new PacketWriter(this);
        writer.putNextInt(this.modeOrdinal);
        writer.putNextInt(this.param);
    }

    @Override
    public void processServer(NetworkPacket packet, Server server, ServerClient client) {
        TimeSkipMode[] modes = TimeSkipMode.values();
        if (modeOrdinal < 0 || modeOrdinal >= modes.length) {
            return;
        }
        TimeSkipManager.startSkip(server, client, modes[modeOrdinal], param);
    }
}
