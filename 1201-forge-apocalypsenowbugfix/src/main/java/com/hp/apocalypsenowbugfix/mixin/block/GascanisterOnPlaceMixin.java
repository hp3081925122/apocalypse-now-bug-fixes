package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.block.GascanisterBlock;
import net.mcreator.apocalypsenow.block.LargegascanisterBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 消除 2 种煤气罐在无火状态下的每 10 刻永久空转自调度（MCR-10），改为放置与邻块更新时按需检测明火。
 */
@Mixin({
        GascanisterBlock.class,
        LargegascanisterBlock.class
})
public abstract class GascanisterOnPlaceMixin {
    @Redirect(
            method = "onPlace",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V"
            )
    )
    private void apocbf$cancelGasCanisterOnPlaceSchedule(Level world, BlockPos pos, Block block, int delay) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            world.scheduleTick(pos, block, delay);
            return;
        }
        if (world instanceof ServerLevel serverLevel) {
            ApocBlockHelper.checkExplosiveCanisterFire(serverLevel, pos, block);
        }
    }

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V"
            )
    )
    private void apocbf$cancelGasCanisterTickReschedule(ServerLevel world, BlockPos pos, Block block, int delay) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            world.scheduleTick(pos, block, delay);
        }
    }
}
