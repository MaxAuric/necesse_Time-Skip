package timeskip.commands;

import necesse.engine.commands.CmdParameter;
import necesse.engine.commands.CommandLog;
import necesse.engine.commands.ModularChatCommand;
import necesse.engine.commands.PermissionLevel;
import necesse.engine.commands.parameterHandlers.IntParameterHandler;
import necesse.engine.commands.parameterHandlers.PresetStringParameterHandler;
import necesse.engine.network.client.Client;
import necesse.engine.network.server.Server;
import necesse.engine.network.server.ServerClient;
import necesse.inventory.container.BedContainer;
import timeskip.TimeSkipManager;
import timeskip.TimeSkipMode;

/**
 * Testing command for Phase 2 (before Bed UI is added in Phase 3):
 * While lying in a bed, run: /timeskip <work|night|hour|days|free> [value]
 */
public class TimeSkipTestCommand extends ModularChatCommand {

    public TimeSkipTestCommand() {
        super(
                "timeskip",
                "Test Time Skip modes while lying in a bed",
                PermissionLevel.USER,
                false,
                new CmdParameter("mode", new PresetStringParameterHandler("work", "night", "hour", "days", "free"), false),
                new CmdParameter("value", new IntParameterHandler(0), true)
        );
    }

    @Override
    public void runModular(Client client, Server server, ServerClient serverClient, Object[] args, String[] errors, CommandLog commandLog) {
        if (serverClient == null || server == null) {
            commandLog.add("Must be run by a connected player.");
            return;
        }
        if (!(serverClient.getContainer() instanceof BedContainer)) {
            commandLog.add("Acuestate primero en una cama para usar /timeskip.");
            return;
        }
        String modeStr = (String) args[0];
        Integer valObj = (Integer) args[1];
        int val = valObj != null ? valObj : 1;

        TimeSkipMode mode;
        switch (modeStr) {
            case "work":
                mode = TimeSkipMode.WORK_HOUR;
                break;
            case "night":
                mode = TimeSkipMode.NIGHT_HOUR;
                break;
            case "hour":
                mode = TimeSkipMode.MANUAL_HOUR;
                break;
            case "days":
                mode = TimeSkipMode.SKIP_DAYS;
                break;
            case "free":
                mode = TimeSkipMode.FREE_SLEEP;
                break;
            default:
                commandLog.add("Modo invalido.");
                return;
        }

        TimeSkipManager.startSkip(server, serverClient, mode, val);
    }
}
