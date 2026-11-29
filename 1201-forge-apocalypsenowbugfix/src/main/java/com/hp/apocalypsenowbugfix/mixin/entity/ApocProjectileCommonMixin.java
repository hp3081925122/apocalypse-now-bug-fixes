package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.entity.BaseballballProjectileEntity;
import net.mcreator.apocalypsenow.entity.ClimbingropewithhookProjectileEntity;
import net.mcreator.apocalypsenow.entity.Cocktelmolotov3ProjectileEntity;
import net.mcreator.apocalypsenow.entity.Coktelmolotov2ProjectileEntity;
import net.mcreator.apocalypsenow.entity.CoktelmolotovvProjectileEntity;
import net.mcreator.apocalypsenow.entity.DynamiteProjectileEntity;
import net.mcreator.apocalypsenow.entity.DynamiteRollProjectileEntity;
import net.mcreator.apocalypsenow.entity.EastereggProjectileEntity;
import net.mcreator.apocalypsenow.entity.ImprovisedbombProjectileEntity;
import net.mcreator.apocalypsenow.entity.ImproviseddynamiterollProjectileEntity;
import net.mcreator.apocalypsenow.entity.ImprovisedgrenadeProjectileEntity;
import net.mcreator.apocalypsenow.entity.NailprojectileEntity;
import net.mcreator.apocalypsenow.entity.PipebombProjectileEntity;
import net.mcreator.apocalypsenow.entity.ShurikenProjectileEntity;
import net.mcreator.apocalypsenow.entity.SpraypeppergasEntity;
import net.mcreator.apocalypsenow.entity.TenisballProjectileEntity;
import net.mcreator.apocalypsenow.entity.ThrowableknifeProjectileEntity;
import net.mcreator.apocalypsenow.entity.ThrowingaxeProjectileEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 全部 18 种投射物双端通用加固（MCR-18）：
 * 1. getPickupItem() 返回副本，防止生存模式拾取耗尽静态单例 PROJECTILE_ITEM 导致全服弹体隐形与弹药系统瘫痪；
 * 2. doPostHurtEffects() 钳制 arrowCount 下限为 0，杜绝负数下溢；
 * 3. tick() 增加 1200 tick（60 秒）存活超时自动销毁，防止永久滞留泄漏。
 */
@Mixin({
        BaseballballProjectileEntity.class,
        ClimbingropewithhookProjectileEntity.class,
        Cocktelmolotov3ProjectileEntity.class,
        Coktelmolotov2ProjectileEntity.class,
        CoktelmolotovvProjectileEntity.class,
        DynamiteProjectileEntity.class,
        DynamiteRollProjectileEntity.class,
        EastereggProjectileEntity.class,
        ImprovisedbombProjectileEntity.class,
        ImproviseddynamiterollProjectileEntity.class,
        ImprovisedgrenadeProjectileEntity.class,
        NailprojectileEntity.class,
        PipebombProjectileEntity.class,
        ShurikenProjectileEntity.class,
        SpraypeppergasEntity.class,
        TenisballProjectileEntity.class,
        ThrowableknifeProjectileEntity.class,
        ThrowingaxeProjectileEntity.class
})
public class ApocProjectileCommonMixin {
    @Inject(method = "getPickupItem", at = @At("RETURN"), cancellable = true)
    private void apocbugfix$copyPickupItem(CallbackInfoReturnable<ItemStack> cir) {
        if (ApocalypseNowBugFixConfig.isProjectileAndExplosiveFixesEnabled()) {
            ItemStack original = cir.getReturnValue();
            if (original != null) {
                cir.setReturnValue(original.copy());
            }
        }
    }

    @Redirect(
            method = "doPostHurtEffects",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;setArrowCount(I)V"
            )
    )
    private void apocbugfix$clampArrowCount(LivingEntity target, int newCount) {
        if (ApocalypseNowBugFixConfig.isProjectileAndExplosiveFixesEnabled()) {
            target.setArrowCount(Math.max(0, newCount));
        } else {
            target.setArrowCount(newCount);
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void apocbugfix$discardExpiredProjectile(CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isProjectileAndExplosiveFixesEnabled()) {
            AbstractArrow self = (AbstractArrow) (Object) this;
            if (!self.level().isClientSide()
                    && self.tickCount > ApocEntityHelper.MAX_PROJECTILE_LIFE_TICKS
                    && !self.isRemoved()) {
                self.discard();
            }
        }
    }
}
