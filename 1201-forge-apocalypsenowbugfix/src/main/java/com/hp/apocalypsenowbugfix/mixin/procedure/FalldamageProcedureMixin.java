package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.procedures.FalldamageProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.eventbus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

/**
 * 修复 FalldamageProcedure 恒为真的 new DamageSource(FALL).is(FALL) 误判，
 * 改为真实检查 event.getSource().is(DamageTypes.FALL) 并以扣血后预期血量判定骨折条件（MCR-28/36）。
 */
@Mixin(FalldamageProcedure.class)
public abstract class FalldamageProcedureMixin {

    @Inject(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void apocalypsenowbugfix$evaluateRealFallDamage(@Nullable Event event, LevelAccessor world, Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (ApocalypseNowBugFixConfig.isMedicalPotionAndCombatFixesEnabled()) {
            cir.setReturnValue(ApocItemAndProcHelper.evaluateFallDamage(event, world, entity));
        }
    }
}
