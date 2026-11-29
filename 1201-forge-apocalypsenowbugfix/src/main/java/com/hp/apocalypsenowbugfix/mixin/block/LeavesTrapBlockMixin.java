package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.block.LeavesTrapBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复树叶陷阱被掉落物、经验球、旁观者或创造模式玩家触发以及客户端写块的问题（MCR-12/MCR-35）。
 */
@Mixin(LeavesTrapBlock.class)
public abstract class LeavesTrapBlockMixin {
    @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
    private void apocbf$filterLeavesTrapInside(BlockState blockstate, Level world, BlockPos pos, Entity entity, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        if (world.isClientSide() || !ApocBlockHelper.isValidTrapTriggerEntity(entity)) {
            ci.cancel();
        }
    }

    @Inject(method = "stepOn", at = @At("HEAD"), cancellable = true)
    private void apocbf$filterLeavesTrapStepOn(Level world, BlockPos pos, BlockState blockstate, Entity entity, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        if (world.isClientSide() || !ApocBlockHelper.isValidTrapTriggerEntity(entity)) {
            ci.cancel();
        }
    }

    @Inject(method = "onProjectileHit", at = @At("HEAD"), cancellable = true)
    private void apocbf$guardLeavesTrapProjectileClient(Level world, BlockState blockstate, BlockHitResult hit, Projectile entity, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled() && world.isClientSide()) {
            ci.cancel();
        }
    }
}
