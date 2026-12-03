package timeskip.patches;

import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.engine.world.WorldEntity;
import net.bytebuddy.asm.Advice;
import timeskip.TimeSkipManager;

/**
 * Drives stepped ultra-fast time skipping and single-player Free Sleep on every server tick.
 */
@ModMethodPatch(target = WorldEntity.class, name = "serverTick", arguments = {})
public class WorldEntityServerTickPatch {

    @Advice.OnMethodExit
    static void onExit(@Advice.This WorldEntity worldEntity) {
        TimeSkipManager.tickServer(worldEntity);
    }
}
