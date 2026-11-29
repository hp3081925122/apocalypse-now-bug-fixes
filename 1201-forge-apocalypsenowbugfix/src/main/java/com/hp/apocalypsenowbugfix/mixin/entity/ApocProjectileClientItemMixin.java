package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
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
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 全部 18 种投射物客户端专用 Mixin（注册到 mixins.json 的 client 段）：
 * 目标 getItem() 标有 @OnlyIn(Dist.CLIENT)，物理专服已裁剪该方法，仅在客户端返回副本防止渲染层篡改静态单例（MCR-18）。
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
public class ApocProjectileClientItemMixin {
    @Inject(method = "getItem", at = @At("RETURN"), cancellable = true)
    private void apocbugfix$copyClientRenderItem(CallbackInfoReturnable<ItemStack> cir) {
        if (ApocalypseNowBugFixConfig.isProjectileAndExplosiveFixesEnabled()) {
            ItemStack original = cir.getReturnValue();
            if (original != null) {
                cir.setReturnValue(original.copy());
            }
        }
    }
}
