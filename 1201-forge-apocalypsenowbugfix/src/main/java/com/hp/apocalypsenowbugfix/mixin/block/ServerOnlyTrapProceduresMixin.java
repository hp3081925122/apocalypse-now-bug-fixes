package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.procedures.LandmineBlockDestroyedByExplosionProcedure;
import net.mcreator.apocalypsenow.procedures.LandmineBlockDestroyedByPlayerProcedure;
import net.mcreator.apocalypsenow.procedures.LeavesTrapEntityWalksOnTheBlockProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为地雷破坏引爆与树叶陷阱塌陷过程补充服务端守卫，禁止客户端写块制造幽灵状态（MCR-12/MCR-35）。
 */
@Mixin({
        LandmineBlockDestroyedByPlayerProcedure.class,
        LandmineBlockDestroyedByExplosionProcedure.class,
        LeavesTrapEntityWalksOnTheBlockProcedure.class
})
public abstract class ServerOnlyTrapProceduresMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$guardServerOnlyTrapProcedures(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        if (world == null || world.isClientSide()) {
            ci.cancel();
        }
    }
}
