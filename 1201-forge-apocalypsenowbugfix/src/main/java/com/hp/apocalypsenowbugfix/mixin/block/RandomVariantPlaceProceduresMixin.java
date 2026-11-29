package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.procedures.LargeshelvesBlockIsPlacedByProcedure;
import net.mcreator.apocalypsenow.procedures.MetalshelvesaddedProcedure;
import net.mcreator.apocalypsenow.procedures.PapertrashBlockAddedProcedure;
import net.mcreator.apocalypsenow.procedures.PlanksABlockAddedProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 4 个放置随机变体方块在双端独立随机替换导致两端撕裂产生幽灵方块的问题（MCR-12/MCR-35），
 * 并防止悬空已销毁的纸垃圾被再次刷回变体方块。
 */
@Mixin({
        LargeshelvesBlockIsPlacedByProcedure.class,
        MetalshelvesaddedProcedure.class,
        PapertrashBlockAddedProcedure.class,
        PlanksABlockAddedProcedure.class
})
public abstract class RandomVariantPlaceProceduresMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$serverOnlyRandomVariantPlace(LevelAccessor world, double x, double y, double z, Entity entity, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        if (world == null || world.isClientSide() || world.getBlockState(BlockPos.containing(x, y, z)).isAir()) {
            ci.cancel();
        }
    }
}
