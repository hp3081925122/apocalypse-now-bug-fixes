package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocBlockHelper;
import net.mcreator.apocalypsenow.procedures.AllbarrelswaterclickProcedure;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 17 种油桶右键打水/倒水时的客户端双端执行、负坐标强转截断、储罐索引越界（1 改 0）与创造扣桶问题（MCR-12/MCR-35）。
 */
@Mixin(AllbarrelswaterclickProcedure.class)
public abstract class AllbarrelswaterclickProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$safeBarrelWaterClick(LevelAccessor world, double x, double y, double z, Player player, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            return;
        }
        ApocBlockHelper.handleBarrelWaterClick(world, x, y, z, player);
        ci.cancel();
    }
}
