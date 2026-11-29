package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.block.ToxicwastebarrelBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * 将核废料桶的辐射范围扫描自调度间隔由每 10 刻节流至每 20 刻一次（MCR-10）。
 */
@Mixin(ToxicwastebarrelBlock.class)
public abstract class ToxicwastebarrelBlockMixin {
    @ModifyArg(
            method = "onPlace",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V"
            ),
            index = 2
    )
    private int apocbf$throttleToxicOnPlace(int delay) {
        return ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled() ? 20 : delay;
    }

    @ModifyArg(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V"
            ),
            index = 2
    )
    private int apocbf$throttleToxicTick(int delay) {
        return ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled() ? 20 : delay;
    }
}
