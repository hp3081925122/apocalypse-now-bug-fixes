package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.init.ApocalypsenowModEntities;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 统一修正全部 111 个实体的追踪半径、Looter1 实体分类与军用空投箱碰撞箱尺寸（MCR-14）。
 */
@Mixin(ApocalypsenowModEntities.class)
public class ApocalypsenowModEntitiesMixin {
    @Inject(method = "register", at = @At("HEAD"), remap = false)
    private static <T extends Entity> void apocbugfix$adjustEntityRegistration(
            String registryname,
            EntityType.Builder<T> entityTypeBuilder,
            CallbackInfoReturnable<RegistryObject<EntityType<T>>> cir
    ) {
        ApocEntityHelper.configureEntityBuilder(registryname, entityTypeBuilder);
    }
}
