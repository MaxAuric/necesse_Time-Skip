package timeskip.patches;

import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.inventory.container.BedContainer;
import net.bytebuddy.asm.Advice;
import timeskip.TimeSkipManager;

/**
 * Cancels an active time skip if its initiator wakes up or closes the bed container.
 */
@ModMethodPatch(target = BedContainer.class, name = "onClose", arguments = {})
public class BedContainerClosePatch {

    @Advice.OnMethodExit
    static void onExit(@Advice.This BedContainer container) {
        TimeSkipManager.onBedContainerClosed(container);
    }
}
