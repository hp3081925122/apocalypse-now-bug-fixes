package com.hp.apocalypsenowbugfix.mixin.core;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocCoreHelper;
import net.mcreator.apocalypsenow.ApocalypsenowMod;
import net.minecraftforge.event.TickEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.AbstractMap;
import java.util.Collection;

/**
 * 修复 ApocalypsenowMod 服务端延迟队列（workQueue）的四重缺陷（MCR-01）：
 * 1. 拦截空任务并将 tick <= 0 钳位为 1，避免永久滞留泄漏；
 * 2. 以单次线性迭代移除到期条目，替代 ConcurrentLinkedQueue#removeAll 的平方级扫描；
 * 3. 单任务执行加异常捕获，防止单个异常打崩主循环或跳过清理；
 * 4. 登记停服清理钩子，切档/停服时清空残留任务。
 * 当环境检测到 MCreator Optimizer 时，本类由 ApocalypseNowBugFixMixinPlugin 自动避让。
 */
@Mixin(value = ApocalypsenowMod.class, remap = false)
public abstract class ApocalypsenowModWorkQueueMixin {
    @Shadow(remap = false)
    @Final
    private static Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue;

    @Inject(method = "queueServerWork", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$safeQueueServerWork(int tick, Runnable action, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isCoreAndServerFixesEnabled()) {
            return;
        }
        ApocCoreHelper.queueServerWorkSafe(workQueue, tick, action);
        ci.cancel();
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, remap = false)
    private void apocbugfix$safeTickWorkQueue(TickEvent.ServerTickEvent event, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isCoreAndServerFixesEnabled()) {
            return;
        }
        ApocCoreHelper.tickServerWorkQueueSafe(workQueue, event);
        ci.cancel();
    }
}
