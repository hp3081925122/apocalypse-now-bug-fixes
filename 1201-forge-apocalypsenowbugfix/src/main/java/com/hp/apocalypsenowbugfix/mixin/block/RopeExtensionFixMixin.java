package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.block.ClimbingropeextensionBlock;
import net.mcreator.apocalypsenow.block.RopeextensionBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 消除 2 种绳索延伸块每 8~10 刻的永久空转自调度（MCR-10），改为垂落到底即休眠并由邻块更新驱动级联断裂与续垂。
 */
@Mixin({
        ClimbingropeextensionBlock.class,
        RopeextensionBlock.class
})
public abstract class RopeExtensionFixMixin extends IronBarsBlock {
    protected RopeExtensionFixMixin(Properties properties) {
        super(properties);
    }

    @Redirect(
            method = "onPlace",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V"
            )
    )
    private void apocbf$scheduleRopeOnPlaceOnlyIfNeeded(Level world, BlockPos pos, Block block, int delay) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            world.scheduleTick(pos, block, delay);
            return;
        }
        if (world instanceof ServerLevel serverLevel) {
            ApocBlockHelper.scheduleRopeExtensionIfNeeded(serverLevel, pos, block, delay);
        }
    }

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V"
            )
    )
    private void apocbf$stopRopeTickLoop(ServerLevel world, BlockPos pos, Block block, int delay) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            world.scheduleTick(pos, block, delay);
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level world, BlockPos pos, Block neighborBlock, BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, world, pos, neighborBlock, fromPos, moving);
        if (world instanceof ServerLevel serverLevel && ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            ApocBlockHelper.onRopeExtensionNeighborChanged(serverLevel, pos, state.getBlock());
        }
    }
}
