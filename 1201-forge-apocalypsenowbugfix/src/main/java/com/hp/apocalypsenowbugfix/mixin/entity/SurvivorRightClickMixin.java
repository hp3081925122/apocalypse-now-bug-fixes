package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.procedures.SurvivorrightclickProcedure;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复幸存者右键交互：将硬编码英文提示转为可翻译键，并在玩家交互后自动持久化该幸存者（MCR-14 / MCR-43）。
 */
@Mixin(SurvivorrightclickProcedure.class)
public class SurvivorRightClickMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$localizeAndPersistSurvivor(Entity entity, Entity sourceentity, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            ci.cancel();
            ApocEntityHelper.executeSurvivorRightClick(entity, sourceentity);
        }
    }
}
