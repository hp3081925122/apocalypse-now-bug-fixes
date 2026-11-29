package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.entity.SpraypeppergasEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 强制胡椒喷雾弹体禁止拾取（Pickup.DISALLOWED），并在命中非发射者目标后立即销毁防止 0 伤反弹滞留（MCR-18 / MCR-19）。
 */
@Mixin(SpraypeppergasEntity.class)
public class SprayPepperGasProjectileMixin {
    @Inject(
            method = {
                    "<init>(Lnet/minecraftforge/network/PlayMessages$SpawnEntity;Lnet/minecraft/world/level/Level;)V",
                    "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V",
                    "<init>(Lnet/minecraft/world/entity/EntityType;DDDLnet/minecraft/world/level/Level;)V",
                    "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;)V"
            },
            at = @At("TAIL"),
            remap = false
    )
    private void apocbugfix$disallowPickup(CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isProjectileAndExplosiveFixesEnabled()) {
            ((AbstractArrow) (Object) this).pickup = AbstractArrow.Pickup.DISALLOWED;
        }
    }

    @Inject(method = "onHitEntity", at = @At("TAIL"))
    private void apocbugfix$discardAfterHitEntity(EntityHitResult entityHitResult, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isProjectileAndExplosiveFixesEnabled()) {
            return;
        }
        AbstractArrow self = (AbstractArrow) (Object) this;
        Entity hit = entityHitResult != null ? entityHitResult.getEntity() : null;
        if (!self.level().isClientSide() && !self.isRemoved() && hit != self.getOwner()) {
            self.discard();
        }
    }

    @Inject(method = "playerTouch", at = @At("TAIL"))
    private void apocbugfix$discardAfterPlayerTouch(Player player, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isProjectileAndExplosiveFixesEnabled()) {
            return;
        }
        AbstractArrow self = (AbstractArrow) (Object) this;
        if (!self.level().isClientSide() && !self.isRemoved() && player != null && player != self.getOwner()) {
            self.discard();
        }
    }
}
