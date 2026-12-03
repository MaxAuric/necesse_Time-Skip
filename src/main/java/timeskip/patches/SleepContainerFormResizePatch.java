package timeskip.patches;

import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.engine.window.GameWindow;
import necesse.gfx.forms.presets.containerComponent.SleepContainerForm;
import net.bytebuddy.asm.Advice;
import timeskip.ui.SleepFormRegistry;

/**
 * Keeps the TimeSkipBedPanel cleanly aligned beside the native Wake Up button
 * when the game window is resized.
 */
@ModMethodPatch(target = SleepContainerForm.class, name = "onWindowResized", arguments = {GameWindow.class})
public class SleepContainerFormResizePatch {

    @Advice.OnMethodExit
    static void onExit(
            @Advice.This SleepContainerForm sleepForm,
            @Advice.Argument(0) GameWindow window
    ) {
        SleepFormRegistry.repositionPanel(sleepForm, window);
    }
}
