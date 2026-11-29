package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.block.RainCollectorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 修复雨水收集器在接满水替换为满水方块后仍尾随调度空刻的问题（MCR-10）。
 */
@Mixin(RainCollectorBlock.class)
public abstract class RainCollectorBlockMixin {
    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V"
            )
    )
    private void apocbf$onlyRescheduleIfStillEmpty(ServerLevel world, BlockPos pos, Block block, int delay) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled() || world.getBlockState(pos).is(block)) {
            world.scheduleTick(pos, block, delay);
        }
    }
}
