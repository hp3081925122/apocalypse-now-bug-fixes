package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.entity.Cocktelmolotov3ProjectileEntity;
import net.mcreator.apocalypsenow.entity.Coktelmolotov2ProjectileEntity;
import net.mcreator.apocalypsenow.entity.CoktelmolotovvProjectileEntity;
import net.mcreator.apocalypsenow.entity.DynamiteProjectileEntity;
import net.mcreator.apocalypsenow.entity.DynamiteRollProjectileEntity;
import net.mcreator.apocalypsenow.entity.ImprovisedbombProjectileEntity;
import net.mcreator.apocalypsenow.entity.ImproviseddynamiterollProjectileEntity;
import net.mcreator.apocalypsenow.entity.ImprovisedgrenadeProjectileEntity;
import net.mcreator.apocalypsenow.entity.PipebombProjectileEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为全部 9 种爆炸/燃烧弹体增加一次性命中幂等锁并立即销毁，杜绝盾牌格挡反弹后再落地引发双倍爆炸/放火（MCR-18）。
 */
@Mixin({
        Cocktelmolotov3ProjectileEntity.class,
        Coktelmolotov2ProjectileEntity.class,
        CoktelmolotovvProjectileEntity.class,
        DynamiteProjectileEntity.class,
        DynamiteRollProjectileEntity.class,
        ImprovisedbombProjectileEntity.class,
        ImproviseddynamiterollProjectileEntity.class,
        ImprovisedgrenadeProjectileEntity.class,
        PipebombProjectileEntity.class
})
public class ExplosiveProjectileIdempotentMixin {
    @Unique
    private boolean apocbugfix$detonated;

    @Inject(method = "onHitEntity", at = @At("HEAD"), cancellable = true)
    private void apocbugfix$guardHitEntityOnce(EntityHitResult result, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isProjectileAndExplosiveFixesEnabled()) {
            return;
        }
        if (this.apocbugfix$detonated) {
            ci.cancel();
            return;
        }
        this.apocbugfix$detonated = true;
        ((AbstractArrow) (Object) this).pickup = AbstractArrow.Pickup.DISALLOWED;
    }

    @Inject(method = "onHitEntity", at = @At("TAIL"))
    private void apocbugfix$discardAfterHitEntity(EntityHitResult result, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isProjectileAndExplosiveFixesEnabled()) {
            AbstractArrow self = (AbstractArrow) (Object) this;
            if (!self.level().isClientSide() && !self.isRemoved()) {
                self.discard();
            }
        }
    }

    @Inject(method = "onHitBlock", at = @At("HEAD"), cancellable = true)
    private void apocbugfix$guardHitBlockOnce(BlockHitResult result, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isProjectileAndExplosiveFixesEnabled()) {
            return;
        }
        if (this.apocbugfix$detonated) {
            ci.cancel();
            return;
        }
        this.apocbugfix$detonated = true;
        ((AbstractArrow) (Object) this).pickup = AbstractArrow.Pickup.DISALLOWED;
    }

    @Inject(method = "onHitBlock", at = @At("TAIL"))
    private void apocbugfix$discardAfterHitBlock(BlockHitResult result, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isProjectileAndExplosiveFixesEnabled()) {
            AbstractArrow self = (AbstractArrow) (Object) this;
            if (!self.level().isClientSide() && !self.isRemoved()) {
                self.discard();
            }
        }
    }
}
