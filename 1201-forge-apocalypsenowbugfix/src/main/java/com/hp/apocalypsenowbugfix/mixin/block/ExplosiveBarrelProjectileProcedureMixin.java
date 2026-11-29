package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.procedures.ExplosiveBarrelOnBlockHitByProjectileProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为炸药桶/煤气罐受弹射物击中引爆过程补充服务端守卫与防重复引爆校验（MCR-12）。
 */
@Mixin(ExplosiveBarrelOnBlockHitByProjectileProcedure.class)
public abstract class ExplosiveBarrelProjectileProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$guardProjectileDetonate(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        if (world == null || world.isClientSide()) {
            ci.cancel();
            return;
        }
        BlockState state = world.getBlockState(BlockPos.containing(x, y, z));
        if (state.isAir() || state.is(Blocks.FIRE)) {
            ci.cancel();
        }
    }
}
