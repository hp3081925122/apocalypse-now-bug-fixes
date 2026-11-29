package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.block.BeartrapactivatedBlock;
import net.mcreator.apocalypsenow.init.ApocalypsenowModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 为已触发捕兽夹补齐原生计划刻复位回调：200 刻后自动转为待上膛捕兽夹，彻底取代每刻向全局延迟队列灌入数百条任务（MCR-01）。
 */
@Mixin(BeartrapactivatedBlock.class)
public abstract class BeartrapactivatedBlockMixin extends Block {
    protected BeartrapactivatedBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        super.tick(state, world, pos, random);
        if (ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled() && world.getBlockState(pos).is(state.getBlock())) {
            world.setBlock(pos, ApocalypsenowModBlocks.BEARTRAPNEUTRAL.get().defaultBlockState(), 3);
        }
    }
}
