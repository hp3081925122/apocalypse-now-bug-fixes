package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.entity.DropboxEntity;
import net.mcreator.apocalypsenow.entity.MedicaldropboxEntity;
import net.mcreator.apocalypsenow.entity.MilitarydropEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 限制 3 种空投箱实体的击退抗性不超过原版属性上限 1.0（修正原值 900.0 越界）。
 */
@Mixin({DropboxEntity.class, MedicaldropboxEntity.class, MilitarydropEntity.class})
public class DropboxAttributesMixin {
    @Inject(method = "createAttributes", at = @At("RETURN"), remap = false)
    private static void apocbugfix$clampDropboxKnockbackResistance(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()) {
            AttributeSupplier.Builder builder = cir.getReturnValue();
            if (builder != null) {
                builder.add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
            }
        }
    }
}
