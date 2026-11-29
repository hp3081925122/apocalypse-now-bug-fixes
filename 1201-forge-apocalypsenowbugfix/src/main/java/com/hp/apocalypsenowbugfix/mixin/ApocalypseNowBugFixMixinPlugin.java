package com.hp.apocalypsenowbugfix.mixin;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Apocalypse Now Bug Fixes 的 Mixin 插件：
 * 1. 自动避让 MCreator Optimizer（避免 workQueue 冲突）；
 * 2. 自动避让 Apocalypse Patches（apoc_patches）的 3D 盔甲缓存 Mixin，确保同装零冲突；
 * 3. 在物理专用服务端（Dist.DEDICATED_SERVER）剥离 ApocalypsenowModCuriosRenderers 上缺失 Dist.CLIENT 的 @SubscribeEvent，根治专服崩服（MCR-03）。
 */
public class ApocalypseNowBugFixMixinPlugin implements IMixinConfigPlugin {
    private boolean hasMCreatorOptimizer;
    private boolean hasApocalypsePatches;

    @Override
    public void onLoad(String mixinPackage) {
        LoadingModList modList = LoadingModList.get();
        if (modList != null) {
            this.hasMCreatorOptimizer = modList.getModFileById("mcreator_optimizer") != null
                    || modList.getModFileById("mcreatoroptimizer") != null;
            this.hasApocalypsePatches = modList.getModFileById("apoc_patches") != null
                    || modList.getModFileById("apocalypse_patches") != null;
        }
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (this.hasMCreatorOptimizer && mixinClassName.endsWith(".ApocalypsenowModWorkQueueMixin")) {
            return false;
        }
        if (this.hasApocalypsePatches && mixinClassName.endsWith(".ArmorBakeLayerCacheMixin")) {
            return false;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (FMLEnvironment.dist == Dist.DEDICATED_SERVER
                && "net.mcreator.apocalypsenow.init.ApocalypsenowModCuriosRenderers".equals(targetClassName)
                && targetClass.methods != null) {
            for (MethodNode method : targetClass.methods) {
                if (method.visibleAnnotations == null) {
                    continue;
                }
                Iterator<AnnotationNode> it = method.visibleAnnotations.iterator();
                while (it.hasNext()) {
                    AnnotationNode ann = it.next();
                    if ("Lnet/minecraftforge/eventbus/api/SubscribeEvent;".equals(ann.desc)) {
                        it.remove();
                    }
                }
            }
        }
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
