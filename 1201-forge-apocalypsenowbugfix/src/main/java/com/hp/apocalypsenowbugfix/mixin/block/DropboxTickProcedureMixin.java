package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.procedures.DropboxcommonOnTickUpdateProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 关闭空投箱旧版服务端烟雾粒子网络广播（已迁移至客户端本地动画刻生成，消除无谓网络发包）。
 */
@Mixin(DropboxcommonOnTickUpdateProcedure.class)
public abstract class DropboxTickProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbf$skipServerDropboxSmokeBroadcast(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            ci.cancel();
        }
    }
}
