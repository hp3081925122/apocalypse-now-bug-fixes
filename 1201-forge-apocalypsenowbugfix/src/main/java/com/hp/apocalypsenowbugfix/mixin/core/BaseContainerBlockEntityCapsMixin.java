package com.hp.apocalypsenowbugfix.mixin.core;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocCoreHelper;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 BaseContainerBlockEntity#invalidateCaps 末尾联动释放 Apocalypse Now 全部 68 个方块实体的
 * 方向物品能力句柄以及 17 个油桶缓存的流体能力句柄，补齐区块卸载与方块移除时的能力释放（MCR-11）。
 */
@Mixin(BaseContainerBlockEntity.class)
public abstract class BaseContainerBlockEntityCapsMixin {
    @Inject(method = "invalidateCaps()V", at = @At("TAIL"), remap = false)
    private void apocbugfix$invalidateModExtraCaps(CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isContainerAndBlockEntityFixesEnabled()) {
            return;
        }
        ApocCoreHelper.invalidateManagedBlockEntityCaps(this);
    }
}
