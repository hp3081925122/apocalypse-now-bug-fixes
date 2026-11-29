package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.block.PaperstrashBlock;
import net.mcreator.apocalypsenow.block.Paperstrashvariant2Block;
import net.mcreator.apocalypsenow.block.Papersvariant2Block;
import net.mcreator.apocalypsenow.block.PapertrashBlock;
import net.mcreator.apocalypsenow.block.PapertrashvariantBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 消除 5 种纸垃圾方块的每刻（1 刻）永久空转自调度风暴（MCR-10），改为邻居更新事件驱动检查下方支撑。
 */
@Mixin({
        PapertrashBlock.class,
        PaperstrashBlock.class,
        PapertrashvariantBlock.class,
        Paperstrashvariant2Block.class,
        Papersvariant2Block.class
})
public abstract class PapertrashTickFixMixin extends Block {
    protected PapertrashTickFixMixin(Properties properties) {
        super(properties);
    }

    @Redirect(
            method = "onPlace",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V"
            )
    )
    private void apocbf$cancelPaperOnPlaceSchedule(Level world, BlockPos pos, Block block, int delay) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            world.scheduleTick(pos, block, delay);
            return;
        }
        if (!world.isClientSide()) {
            ApocBlockHelper.checkPaperTrashSupport(world, pos, world.getBlockState(pos));
        }
    }

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V"
            )
    )
    private void apocbf$cancelPaperTickReschedule(ServerLevel world, BlockPos pos, Block block, int delay) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            world.scheduleTick(pos, block, delay);
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level world, BlockPos pos, Block neighborBlock, BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, world, pos, neighborBlock, fromPos, moving);
        if (!world.isClientSide() && ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            ApocBlockHelper.checkPaperTrashSupport(world, pos, state);
        }
    }
}
