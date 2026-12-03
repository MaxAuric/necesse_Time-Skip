package timeskip.patches;

import necesse.engine.modLoader.annotations.ModConstructorPatch;
import necesse.engine.network.client.Client;
import necesse.gfx.forms.presets.containerComponent.SleepContainerForm;
import necesse.inventory.container.BedContainer;
import net.bytebuddy.asm.Advice;
import timeskip.ui.SleepFormRegistry;

/**
 * Mounts the TimeSkipBedPanel inside Necesse's native SleepContainerForm
 * whenever a player lies down in a bed.
 */
@ModConstructorPatch(target = SleepContainerForm.class, arguments = {Client.class, BedContainer.class})
public class SleepContainerFormInitPatch {

    @Advice.OnMethodExit
    static void onExit(
            @Advice.This SleepContainerForm sleepForm,
            @Advice.Argument(0) Client client
    ) {
        SleepFormRegistry.attachPanel(sleepForm, client);
    }
}
