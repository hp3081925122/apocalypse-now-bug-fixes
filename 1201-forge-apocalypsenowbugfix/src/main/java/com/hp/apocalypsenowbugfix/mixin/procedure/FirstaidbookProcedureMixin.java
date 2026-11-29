package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.init.ApocalypsenowModItems;
import net.mcreator.apocalypsenow.procedures.FirstaidbookRightClickedInAirProcedure;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为急救手册技能书进度颁发补齐 _adv != null 判空与服务端/创造模式守卫（MCR-31/35）。
 */
@Mixin(FirstaidbookRightClickedInAirProcedure.class)
public abstract class FirstaidbookProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$intercept(Entity entity, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isItemAndProcedureFixesEnabled()) {
            ApocItemAndProcHelper.grantBookAdvancement(entity, ApocalypsenowModItems.FIRSTAIDBOOK.get(), ApocItemAndProcHelper.ADV_FIRSTWORLD_DOCTOR);
            ci.cancel();
        }
    }
}
