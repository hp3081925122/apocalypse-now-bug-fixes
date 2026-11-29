package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.procedures.PanLivingEntityIsHitWithToolProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复平底锅命中生物时引用未注册音效 apocalypsenow:panhitting 返回 null 导致 100% 空指针崩溃的问题。
 */
@Mixin(PanLivingEntityIsHitWithToolProcedure.class)
public abstract class PanSoundCrashProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$playSafePanSound(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isItemAndProcedureFixesEnabled()) {
            ApocItemAndProcHelper.playSafePanHitSound(world, x, y, z);
            ci.cancel();
        }
    }
}
