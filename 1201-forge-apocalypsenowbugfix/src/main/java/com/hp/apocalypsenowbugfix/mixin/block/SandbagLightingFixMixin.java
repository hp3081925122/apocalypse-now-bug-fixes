package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.block.SandbagsslabBlock;
import net.mcreator.apocalypsenow.block.SandbagsstarBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复沙袋半砖与沙袋楼梯硬覆写零遮光的问题（MCR-09），恢复原版方块基类光照衰减判定。
 */
@Mixin({
        SandbagsslabBlock.class,
        SandbagsstarBlock.class
})
public abstract class SandbagLightingFixMixin {
    @Inject(method = "getLightBlock", at = @At("HEAD"), cancellable = true)
    private void apocbf$restoreVanillaLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            cir.setReturnValue(ApocBlockHelper.computeVanillaLightBlock(state, worldIn, pos));
        }
    }
}
