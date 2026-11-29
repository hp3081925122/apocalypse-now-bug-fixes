package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.procedures.PeppersprayRightclickedProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复胡椒喷雾发射漏调用 setOwner(entity) 导致 100% 失效的问题，并禁止拾取烟雾弹体（MCR-18 / MCR-19）。
 */
@Mixin(PeppersprayRightclickedProcedure.class)
public class PepperSprayProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$fixPepperSprayLaunch(
            LevelAccessor world,
            double x,
            double y,
            double z,
            Entity entity,
            ItemStack itemstack,
            CallbackInfo ci
    ) {
        if (ApocalypseNowBugFixConfig.isProjectileAndExplosiveFixesEnabled()) {
            ci.cancel();
            ApocEntityHelper.executePepperSpray(world, x, y, z, entity, itemstack);
        }
    }
}
