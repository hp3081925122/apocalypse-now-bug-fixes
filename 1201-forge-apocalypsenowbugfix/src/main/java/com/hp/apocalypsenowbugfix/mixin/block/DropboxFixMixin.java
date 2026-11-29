package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.block.DropboxcommonBlock;
import net.mcreator.apocalypsenow.block.MedicalairdropboxBlock;
import net.mcreator.apocalypsenow.block.MilitaryairdropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 消除 3 种空投箱每 10 刻服务端广播烟雾粒子包的空转自调度风暴（MCR-10）：
 * 保留父类下落方块的重力下落逻辑，改为在客户端本地动画刻生成信号烟雾（不引用任何客户端专用类）。
 */
@Mixin({
        DropboxcommonBlock.class,
        MedicalairdropboxBlock.class,
        MilitaryairdropBlock.class
})
public abstract class DropboxFixMixin extends FallingBlock {
    protected DropboxFixMixin(Properties properties) {
        super(properties);
    }

    @Redirect(
            method = "onPlace",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V"
            )
    )
    private void apocbf$cancelDropboxOnPlaceSchedule(Level world, BlockPos pos, Block block, int delay) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            world.scheduleTick(pos, block, delay);
        }
    }

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V"
            )
    )
    private void apocbf$cancelDropboxTickReschedule(ServerLevel world, BlockPos pos, Block block, int delay) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            world.scheduleTick(pos, block, delay);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        ApocBlockHelper.spawnDropboxSmokeClient(level, pos, random);
    }
}
