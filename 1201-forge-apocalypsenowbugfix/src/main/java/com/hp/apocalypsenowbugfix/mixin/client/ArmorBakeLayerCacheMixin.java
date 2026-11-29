package com.hp.apocalypsenowbugfix.mixin.client;

import com.hp.apocalypsenowbugfix.client.ApocClientHelper;
import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 缓存末日降临全部 87 个 3D 盔甲类（205 槽位 / 393 处）的每帧 bakeLayer 模型构建（MCR-37）。
 * 检测到 apoc_patches 时由 Mixin 插件自动避让。
 */
@Mixin(value = ForgeHooksClient.class, remap = false)
public abstract class ArmorBakeLayerCacheMixin {
    @Inject(method = "getArmorModel", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocfix$cacheApocArmorModel(
            LivingEntity entityLiving,
            ItemStack itemStack,
            EquipmentSlot slot,
            HumanoidModel<?> defaultModel,
            CallbackInfoReturnable<Model> cir
    ) {
        if (!ApocalypseNowBugFixConfig.isClientRenderCacheEnabled() || itemStack == null || itemStack.isEmpty()) {
            return;
        }
        IClientItemExtensions ext = IClientItemExtensions.of(itemStack);
        if (!ApocClientHelper.isApocArmorExtensions(itemStack, ext)) {
            return;
        }
        Model cached = ApocClientHelper.getOrBuildArmorModel(ext, entityLiving, itemStack, slot, defaultModel);
        if (cached != null) {
            cir.setReturnValue(cached);
        }
    }
}
