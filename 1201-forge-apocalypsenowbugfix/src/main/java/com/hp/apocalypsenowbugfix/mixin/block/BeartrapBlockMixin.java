package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.block.BeartrapBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复捕兽夹被掉落物、经验球、旁观者或创造模式玩家触发及客户端造幽灵方块的问题（MCR-12/MCR-35）。
 */
@Mixin(BeartrapBlock.class)
public abstract class BeartrapBlockMixin {
    @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
    private void apocbf$filterBeartrapInside(BlockState blockstate, Level world, BlockPos pos, Entity entity, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        if (world.isClientSide() || !ApocBlockHelper.isValidTrapTriggerEntity(entity)) {
            ci.cancel();
        }
    }

    @Inject(method = "stepOn", at = @At("HEAD"), cancellable = true)
    private void apocbf$filterBeartrapStepOn(Level world, BlockPos pos, BlockState blockstate, Entity entity, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        if (world.isClientSide() || !ApocBlockHelper.isValidTrapTriggerEntity(entity)) {
            ci.cancel();
        }
    }
}
