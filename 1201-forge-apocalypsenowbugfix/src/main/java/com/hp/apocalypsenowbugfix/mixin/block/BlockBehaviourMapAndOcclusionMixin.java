package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 在原版方块基类构造尾声修补末日降临方块的地图色、栏杆无遮挡及实心立方体遮挡与红石传导（MCR-07/MCR-09），
 * 并在默认地图色读取处提供兜底保护。
 */
@Mixin(BlockBehaviour.class)
public abstract class BlockBehaviourMapAndOcclusionMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void apocbf$patchPropertiesOnInit(BlockBehaviour.Properties properties, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        String className = this.getClass().getName();
        if (!className.startsWith(ApocBlockHelper.APOC_BLOCK_PACKAGE_PREFIX)) {
            return;
        }
        ApocBlockHelper.patchBlockPropertiesOnInit(className, properties);
    }

    @Inject(method = "defaultMapColor", at = @At("RETURN"), cancellable = true)
    private void apocbf$fallbackDefaultMapColor(CallbackInfoReturnable<MapColor> cir) {
        if (cir.getReturnValue() != MapColor.NONE || !ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        MapColor patched = ApocBlockHelper.getMapColorForBlock(this);
        if (patched != null) {
            cir.setReturnValue(patched);
        }
    }
}
