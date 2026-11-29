package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.procedures.PapertrashUpdateTickProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 接管纸垃圾更新过程，确保旧存档残留计划刻或直接调用也能在服务端正确判断非支撑方块（MCR-10）。
 */
@Mixin(PapertrashUpdateTickProcedure.class)
public abstract class PapertrashTickProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$safeCheckPaperSupport(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        if (world != null && !world.isClientSide()) {
            BlockPos pos = BlockPos.containing(x, y, z);
            ApocBlockHelper.checkPaperTrashSupport(world, pos, world.getBlockState(pos));
        }
        ci.cancel();
    }
}
