package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.entity.CockroachEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 为蟑螂补齐节肢生物分类 MobType.ARTHROPOD，并优化 isFood 避免每次查询构造新 Ingredient（MCR-36）。
 */
@Mixin(CockroachEntity.class)
public class CockroachFixMixin {
    @Inject(method = "getMobType", at = @At("HEAD"), cancellable = true)
    private void apocbugfix$returnArthropodMobType(CallbackInfoReturnable<MobType> cir) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            cir.setReturnValue(MobType.ARTHROPOD);
        }
    }

    @Inject(method = "isFood", at = @At("HEAD"), cancellable = true)
    private void apocbugfix$fastIsFood(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            cir.setReturnValue(stack != null && stack.is(Items.BREAD));
        }
    }
}
