package com.hp.apocalypsenowbugfix.mixin.core;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.procedures.CorpseclothguiThisGUIIsOpenedProcedure;
import net.mcreator.apocalypsenow.procedures.CorpsesackGUIThisGUIIsClosedProcedure;
import net.mcreator.apocalypsenow.procedures.CorpsesackGUIThisGUIIsOpenedProcedure;
import net.mcreator.apocalypsenow.procedures.HiddenstashGUIThisGUIIsClosedProcedure;
import net.mcreator.apocalypsenow.procedures.HiddenstashGUIThisGUIIsOpenedProcedure;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 24 个容器菜单在开关界面时双端同时播放音效导致发包者听到双倍重叠音效的问题（MCR-35）。
 * 仅拦截客户端本地重复播音，由服务端单次 playSound 统一同步给打开者及附近玩家。
 */
@Mixin(
        value = {
                HiddenstashGUIThisGUIIsOpenedProcedure.class,
                HiddenstashGUIThisGUIIsClosedProcedure.class,
                CorpsesackGUIThisGUIIsOpenedProcedure.class,
                CorpsesackGUIThisGUIIsClosedProcedure.class,
                CorpseclothguiThisGUIIsOpenedProcedure.class
        },
        remap = false
)
public abstract class ApocContainerMenuSoundProceduresMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocbugfix$skipClientDuplicateContainerSound(
            LevelAccessor world,
            double x,
            double y,
            double z,
            CallbackInfo ci
    ) {
        if (ApocalypseNowBugFixConfig.isContainerAndBlockEntityFixesEnabled()
                && (world == null || world.isClientSide())) {
            ci.cancel();
        }
    }
}
