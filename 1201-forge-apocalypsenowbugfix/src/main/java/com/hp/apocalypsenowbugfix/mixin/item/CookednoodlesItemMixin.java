package com.hp.apocalypsenowbugfix.mixin.item;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.item.CookednoodlesItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复熟泡面（CookednoodlesItem）误返回 UseAnim.NONE 与 0 刻使用时长导致无法食用的问题。
 */
@Mixin(CookednoodlesItem.class)
public abstract class CookednoodlesItemMixin {

    @Inject(method = "getUseAnimation", at = @At("HEAD"), cancellable = true)
    private void apocalypsenowbugfix$fixUseAnimation(ItemStack itemstack, CallbackInfoReturnable<UseAnim> cir) {
        if (ApocalypseNowBugFixConfig.isItemAndProcedureFixesEnabled()) {
            cir.setReturnValue(UseAnim.EAT);
        }
    }

    @Inject(method = "getUseDuration", at = @At("HEAD"), cancellable = true)
    private void apocalypsenowbugfix$fixUseDuration(ItemStack itemstack, CallbackInfoReturnable<Integer> cir) {
        if (ApocalypseNowBugFixConfig.isItemAndProcedureFixesEnabled()) {
            cir.setReturnValue(32);
        }
    }
}
