package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.entity.ClimbingropewithhookProjectileEntity;
import net.mcreator.apocalypsenow.procedures.TestProcedure;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 根治攀岩绳 0 伤害暴击反弹无限刷绳钩漏洞，确保命中实体或方块均只触发一次并立刻销毁（MCR-18 / MCR-19）。
 */
@Mixin(ClimbingropewithhookProjectileEntity.class)
public class ClimbingRopeProjectileMixin {
    @Unique
    private boolean apocbugfix$handled;

    @Inject(method = "onHitEntity", at = @At("HEAD"), cancellable = true)
    private void apocbugfix$preventRopeBounceDupe(EntityHitResult entityHitResult, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isProjectileAndExplosiveFixesEnabled()) {
            return;
        }
        ci.cancel();
        if (this.apocbugfix$handled) {
            return;
        }
        this.apocbugfix$handled = true;
        ApocEntityHelper.handleClimbingRopeHitEntity((AbstractArrow) (Object) this);
    }

    @Inject(method = "onHitBlock", at = @At("HEAD"), cancellable = true)
    private void apocbugfix$handleRopeHitBlockSafely(BlockHitResult blockHitResult, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isProjectileAndExplosiveFixesEnabled()) {
            return;
        }
        ci.cancel();
        if (this.apocbugfix$handled) {
            return;
        }
        this.apocbugfix$handled = true;
        AbstractArrow self = (AbstractArrow) (Object) this;
        boolean creativeShot = self.pickup == AbstractArrow.Pickup.CREATIVE_ONLY;
        self.pickup = AbstractArrow.Pickup.DISALLOWED;
        ApocEntityHelper.setRopeCreativeShot(creativeShot);
        try {
            TestProcedure.execute(
                    self.level(),
                    (double) blockHitResult.getBlockPos().getX(),
                    (double) blockHitResult.getBlockPos().getY(),
                    (double) blockHitResult.getBlockPos().getZ(),
                    self.getOwner()
            );
        } finally {
            ApocEntityHelper.setRopeCreativeShot(false);
            if (!self.level().isClientSide() && !self.isRemoved()) {
                self.discard();
            }
        }
    }
}
