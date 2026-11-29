package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.procedures.SuturekituseProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复缝合包先消耗后给空气加冷却、双端扣物与延时闭包无存活校验的问题（MCR-23/35）。
 */
@Mixin(SuturekituseProcedure.class)
public abstract class SuturekitProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$intercept(LevelAccessor world, Entity entity, ItemStack itemstack, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isMedicalPotionAndCombatFixesEnabled()) {
            ApocItemAndProcHelper.handleSutureKit(world, entity, itemstack);
            ci.cancel();
        }
    }
}
