package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.procedures.IroncanteenrightclickProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复铁水壶双端扣耐久、饥饿/饱和度溢出与硬编码英文提示（MCR-23/35/43）。
 */
@Mixin(IroncanteenrightclickProcedure.class)
public abstract class IroncanteenDrinkProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$intercept(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isItemAndProcedureFixesEnabled()) {
            ApocItemAndProcHelper.handleDrinkCanteen(world, x, y, z, entity, itemstack, 9, 50);
            ci.cancel();
        }
    }
}
