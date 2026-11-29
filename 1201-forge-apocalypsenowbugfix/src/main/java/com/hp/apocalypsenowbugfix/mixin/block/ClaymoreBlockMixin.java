package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.block.ClaymoreBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复绊雷（Claymore）客户端红石写块以及创造模式破坏仍 60% 爆炸的问题（MCR-12/MCR-35）。
 */
@Mixin(ClaymoreBlock.class)
public abstract class ClaymoreBlockMixin {
    @Inject(method = "neighborChanged", at = @At("HEAD"), cancellable = true)
    private void apocbf$guardClaymoreRedstoneClient(BlockState blockstate, Level world, BlockPos pos, Block neighborBlock, BlockPos fromPos, boolean moving, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled() && world.isClientSide()) {
            ci.cancel();
        }
    }

    @Inject(method = "onDestroyedByPlayer", at = @At("HEAD"), cancellable = true, remap = false)
    private void apocbf$preventCreativeClaymoreExplosion(
            BlockState blockstate,
            Level world,
            BlockPos pos,
            Player entity,
            boolean willHarvest,
            FluidState fluid,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        if (world.isClientSide() || entity == null || entity.isCreative() || entity.isSpectator()) {
            ((Block) (Object) this).playerWillDestroy(world, pos, blockstate, entity);
            cir.setReturnValue(world.setBlock(pos, fluid.createLegacyBlock(), world.isClientSide() ? 11 : 3));
        }
    }
}
