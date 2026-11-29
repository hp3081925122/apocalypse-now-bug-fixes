package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.init.ApocalypsenowModItems;
import net.mcreator.apocalypsenow.procedures.CraftsandwoodIIrightclickProcedure;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为备用木工技能书进度过程补齐 _adv != null 判空与服务端/创造模式守卫（MCR-31/35）。
 */
@Mixin(CraftsandwoodIIrightclickProcedure.class)
public abstract class CraftsandwoodIIAltBookProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$intercept(Entity entity, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isItemAndProcedureFixesEnabled()) {
            ApocItemAndProcHelper.grantBookAdvancement(entity, ApocalypsenowModItems.CRAFTS_AND_WOOD.get(), ApocItemAndProcHelper.ADV_BOB_THE_CONSTRUCTOR);
            ci.cancel();
        }
    }
}
