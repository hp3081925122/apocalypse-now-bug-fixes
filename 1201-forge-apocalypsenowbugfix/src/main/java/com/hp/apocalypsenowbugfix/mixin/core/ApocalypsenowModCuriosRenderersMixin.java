package com.hp.apocalypsenowbugfix.mixin.core;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocCoreHelper;
import net.mcreator.apocalypsenow.init.ApocalypsenowModCuriosRenderers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 ApocalypsenowModCuriosRenderers 缺失 Dist.CLIENT 隔离导致物理专服崩溃（MCR-03）
 * 以及 clientSetup 阶段并发注册 41 个 Curios 渲染器的问题（MCR-02）。
 * 本类刻意不引用任何仅客户端类，保证在专用服务端安全加载。
 */
@Mixin(value = ApocalypsenowModCuriosRenderers.class, remap = false)
public abstract class ApocalypsenowModCuriosRenderersMixin {
    @Shadow(remap = false)
    public static void clientSetup(FMLClientSetupEvent evt) {
        throw new AssertionError();
    }

    @Inject(method = "registerLayers", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$guardRegisterLayers(CallbackInfo ci) {
        if (FMLEnvironment.dist != Dist.CLIENT) {
            ci.cancel();
        }
    }

    @Inject(method = "clientSetup", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$guardAndDeferClientSetup(FMLClientSetupEvent evt, CallbackInfo ci) {
        if (FMLEnvironment.dist != Dist.CLIENT) {
            ci.cancel();
            return;
        }
        if (!ApocalypseNowBugFixConfig.isCoreAndServerFixesEnabled()) {
            return;
        }
        if (ApocCoreHelper.beginCuriosSetupDefer(evt, () -> clientSetup(evt))) {
            ci.cancel();
        }
    }
}
