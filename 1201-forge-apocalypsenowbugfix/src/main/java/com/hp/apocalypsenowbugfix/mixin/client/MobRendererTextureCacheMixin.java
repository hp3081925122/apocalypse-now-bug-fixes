package com.hp.apocalypsenowbugfix.mixin.client;

import com.hp.apocalypsenowbugfix.client.ApocClientHelper;
import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 缓存 Apocalypse Now 全部 93 个生物渲染器的纹理 ResourceLocation，消除每帧渲染时的重复字符串解析与对象分配（MCR-39）。
 */
@Mixin(LivingEntityRenderer.class)
public abstract class MobRendererTextureCacheMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Redirect(
            method = "getRenderType(Lnet/minecraft/world/entity/LivingEntity;ZZZ)Lnet/minecraft/client/renderer/RenderType;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;getTextureLocation(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/resources/ResourceLocation;"
            )
    )
    private ResourceLocation apocfix$cacheApocalypseMobTexture(LivingEntityRenderer renderer, Entity entity) {
        Class<?> rendererClass = renderer.getClass();
        if (!ApocalypseNowBugFixConfig.isClientRenderCacheEnabled()
                || !rendererClass.getName().startsWith("net.mcreator.apocalypsenow.client.renderer.")) {
            return renderer.getTextureLocation(entity);
        }
        ResourceLocation cached = ApocClientHelper.getCachedMobTexture(rendererClass);
        if (cached != null) {
            return cached;
        }
        ResourceLocation resolved = renderer.getTextureLocation(entity);
        ApocClientHelper.cacheMobTexture(rendererClass, resolved);
        return resolved;
    }
}
