package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.procedures.SliptRightClickedInAirProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复夹板先消耗归零再给空气加冷却与双端扣物的问题（MCR-23/35）。
 */
@Mixin(SliptRightClickedInAirProcedure.class)
public abstract class SplintProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$intercept(Entity entity, ItemStack itemstack, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isMedicalPotionAndCombatFixesEnabled()) {
            ApocItemAndProcHelper.handleSplint(entity, itemstack);
            ci.cancel();
        }
    }
}
