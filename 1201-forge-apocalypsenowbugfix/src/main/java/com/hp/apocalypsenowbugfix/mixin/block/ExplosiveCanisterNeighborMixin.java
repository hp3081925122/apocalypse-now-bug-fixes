package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.block.ExplosiveBarrelBlock;
import net.mcreator.apocalypsenow.block.GascanisterBlock;
import net.mcreator.apocalypsenow.block.LargegascanisterBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 为 2 种煤气罐与炸药桶补齐邻块更新明火检测：上方着火时单次调度 60 刻防重入引信（MCR-10），
 * 同步修复原本缺失调度入口导致炸药桶明火无法引爆的缺陷。
 */
@Mixin({
        GascanisterBlock.class,
        LargegascanisterBlock.class,
        ExplosiveBarrelBlock.class
})
public abstract class ExplosiveCanisterNeighborMixin extends Block {
    protected ExplosiveCanisterNeighborMixin(Properties properties) {
        super(properties);
    }

    @Override
    public void neighborChanged(BlockState state, Level world, BlockPos pos, Block neighborBlock, BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, world, pos, neighborBlock, fromPos, moving);
        if (world instanceof ServerLevel serverLevel && ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            ApocBlockHelper.checkExplosiveCanisterFire(serverLevel, pos, state.getBlock());
        }
    }
}
