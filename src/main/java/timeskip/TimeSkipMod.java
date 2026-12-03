package timeskip;

import necesse.engine.commands.CommandsManager;
import necesse.engine.modLoader.annotations.ModEntry;
import timeskip.commands.TimeSkipTestCommand;

@ModEntry
public class TimeSkipMod {

    public void init() {
        System.out.println("[Time Skip] Mod initialized for Necesse 1.4.0!");
        CommandsManager.registerServerCommand(new TimeSkipTestCommand());
    }

    public void initResources() {
        // Native game resources and locale/*.lang files are loaded automatically by Necesse
    }

    public void postInit() {
        // Post-initialization hooks if needed
    }
}
