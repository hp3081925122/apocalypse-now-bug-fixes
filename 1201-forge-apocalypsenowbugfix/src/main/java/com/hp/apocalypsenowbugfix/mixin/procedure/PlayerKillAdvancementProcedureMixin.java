package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.procedures.PlayerkillaponowadavcenProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

/**
 * 修复击杀僵尸颁发原版进度过程 75 处 getOrStartProgress(_adv) 缺失 _adv != null 判空的崩溃风险（MCR-31）。
 */
@Mixin(PlayerkillaponowadavcenProcedure.class)
public abstract class PlayerKillAdvancementProcedureMixin {

    @Inject(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void apocalypsenowbugfix$guardNullKillAdvancement(@Nullable Event event, Entity entity, Entity sourceentity, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isItemAndProcedureFixesEnabled()
                && ApocItemAndProcHelper.shouldSkipKillAdvancement(event, entity, sourceentity)) {
            ci.cancel();
        }
    }
}
