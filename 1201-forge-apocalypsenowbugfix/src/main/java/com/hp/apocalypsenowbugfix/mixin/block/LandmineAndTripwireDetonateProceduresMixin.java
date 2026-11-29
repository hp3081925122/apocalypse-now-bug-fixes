package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.procedures.LandmineEntityWalksOnTheBlockProcedure;
import net.mcreator.apocalypsenow.procedures.TripwirebombRedstoneOnProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为地雷踩踏引爆与绊雷红石引爆补充服务端守卫与同刻防重复引爆校验（MCR-12/MCR-35）。
 */
@Mixin({
        LandmineEntityWalksOnTheBlockProcedure.class,
        TripwirebombRedstoneOnProcedure.class
})
public abstract class LandmineAndTripwireDetonateProceduresMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$guardDetonateServerAndNonAir(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        if (world == null || world.isClientSide() || world.getBlockState(BlockPos.containing(x, y, z)).isAir()) {
            ci.cancel();
        }
    }
}
