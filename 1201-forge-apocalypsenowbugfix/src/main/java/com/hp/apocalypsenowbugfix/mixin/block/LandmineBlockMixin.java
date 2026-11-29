package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.block.LandmineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复地雷被掉落物/经验球/创造/旁观者触发、客户端写块以及创造模式破坏仍 60% 爆炸的问题（MCR-12/MCR-35）。
 */
@Mixin(LandmineBlock.class)
public abstract class LandmineBlockMixin {
    @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
    private void apocbf$filterLandmineInside(BlockState blockstate, Level world, BlockPos pos, Entity entity, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        if (world.isClientSide() || !ApocBlockHelper.isValidTrapTriggerEntity(entity)) {
            ci.cancel();
        }
    }

    @Inject(method = "stepOn", at = @At("HEAD"), cancellable = true)
    private void apocbf$filterLandmineStepOn(Level world, BlockPos pos, BlockState blockstate, Entity entity, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        if (world.isClientSide() || !ApocBlockHelper.isValidTrapTriggerEntity(entity)) {
            ci.cancel();
        }
    }

    @Inject(method = "neighborChanged", at = @At("HEAD"), cancellable = true)
    private void apocbf$guardLandmineRedstoneClient(BlockState blockstate, Level world, BlockPos pos, Block neighborBlock, BlockPos fromPos, boolean moving, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled() && world.isClientSide()) {
            ci.cancel();
        }
    }

    @Inject(method = "onProjectileHit", at = @At("HEAD"), cancellable = true)
    private void apocbf$guardLandmineProjectileClient(Level world, BlockState blockstate, BlockHitResult hit, Projectile entity, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled() && world.isClientSide()) {
            ci.cancel();
        }
    }

    @Inject(method = "onDestroyedByPlayer", at = @At("HEAD"), cancellable = true, remap = false)
    private void apocbf$preventCreativeLandmineExplosion(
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
