package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 为方块状态地图色查询提供兜底保护：当原版地图或小地图查询到无色且属于末日降临 197 个可见方块时返回补齐颜色（MCR-07）。
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMapColorMixin {
    @Shadow
    public abstract Block getBlock();

    @Inject(method = "getMapColor", at = @At("RETURN"), cancellable = true)
    private void apocbf$fallbackStateMapColor(BlockGetter level, BlockPos pos, CallbackInfoReturnable<MapColor> cir) {
        if (cir.getReturnValue() != MapColor.NONE || !ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        MapColor patched = ApocBlockHelper.getMapColorForBlock(this.getBlock());
        if (patched != null) {
            cir.setReturnValue(patched);
        }
    }
}
