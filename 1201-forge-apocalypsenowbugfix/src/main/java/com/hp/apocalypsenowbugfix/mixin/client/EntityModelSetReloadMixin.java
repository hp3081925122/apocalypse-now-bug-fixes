package com.hp.apocalypsenowbugfix.mixin.client;

import com.hp.apocalypsenowbugfix.client.ApocClientHelper;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在资源重载刷新实体模型集时清空 3D 盔甲模型缓存，确保兼容资源包热重载。
 */
@Mixin(EntityModelSet.class)
public abstract class EntityModelSetReloadMixin {
    @Inject(method = "onResourceManagerReload", at = @At("TAIL"))
    private void apocfix$clearArmorCacheOnReload(ResourceManager resourceManager, CallbackInfo ci) {
        ApocClientHelper.clearArmorModelCache();
    }
}
