package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.procedures.BarbellToolInHandTickProcedure;
import net.mcreator.apocalypsenow.procedures.BombsquadBootsTickEventProcedure;
import net.mcreator.apocalypsenow.procedures.BombsquadbodyProcedure;
import net.mcreator.apocalypsenow.procedures.BombsquadeffectProcedure;
import net.mcreator.apocalypsenow.procedures.BuletprooftvestBodyTickEventProcedure;
import net.mcreator.apocalypsenow.procedures.DivingsuitBodyTickEventProcedure;
import net.mcreator.apocalypsenow.procedures.DivingsuitBootsTickEventProcedure;
import net.mcreator.apocalypsenow.procedures.DivingsuitHelmetTickEventProcedure;
import net.mcreator.apocalypsenow.procedures.FirefigtherHelmetTickEventProcedure;
import net.mcreator.apocalypsenow.procedures.FootballarmorBodyTickEventProcedure;
import net.mcreator.apocalypsenow.procedures.GPNVG18HELMETHelmetTickEventProcedure;
import net.mcreator.apocalypsenow.procedures.JuggernautbodyProcedure;
import net.mcreator.apocalypsenow.procedures.MilitarybulletprooftvestBodyTickEventProcedure;
import net.mcreator.apocalypsenow.procedures.MilitaryriotamorLeggingsTickEventProcedure;
import net.mcreator.apocalypsenow.procedures.Nv8160WhileBaubleIsEquippedTickProcedure;
import net.mcreator.apocalypsenow.procedures.Ps31nvgWhileBaubleIsEquippedTickProcedure;
import net.mcreator.apocalypsenow.procedures.SWATBodyTickEventProcedure;
import net.mcreator.apocalypsenow.procedures.SackHelmetTickEventProcedure;
import net.mcreator.apocalypsenow.procedures.SpecOpsHelmetTickEventProcedure;
import net.mcreator.apocalypsenow.procedures.SwatbootstickeventProcedure;
import net.mcreator.apocalypsenow.procedures.SwatriottickeventProcedure;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 统一节流全部 21 个高频装备刻过程（防爆靴、防弹衣、潜水服、消防服、防暴服、夜视仪饰品等）的每刻 addEffect 同步风暴（MCR-27）。
 */
@Mixin({
        BarbellToolInHandTickProcedure.class,
        BombsquadBootsTickEventProcedure.class,
        BombsquadbodyProcedure.class,
        BombsquadeffectProcedure.class,
        BuletprooftvestBodyTickEventProcedure.class,
        DivingsuitBodyTickEventProcedure.class,
        DivingsuitBootsTickEventProcedure.class,
        DivingsuitHelmetTickEventProcedure.class,
        FirefigtherHelmetTickEventProcedure.class,
        FootballarmorBodyTickEventProcedure.class,
        GPNVG18HELMETHelmetTickEventProcedure.class,
        JuggernautbodyProcedure.class,
        MilitarybulletprooftvestBodyTickEventProcedure.class,
        MilitaryriotamorLeggingsTickEventProcedure.class,
        Nv8160WhileBaubleIsEquippedTickProcedure.class,
        Ps31nvgWhileBaubleIsEquippedTickProcedure.class,
        SWATBodyTickEventProcedure.class,
        SackHelmetTickEventProcedure.class,
        SpecOpsHelmetTickEventProcedure.class,
        SwatbootstickeventProcedure.class,
        SwatriottickeventProcedure.class
})
public abstract class ArmorTickEffectThrottleMixin {

    @Redirect(
            method = "execute(Lnet/minecraft/world/entity/Entity;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z"
            )
    )
    private static boolean apocalypsenowbugfix$throttleArmorAddEffect(LivingEntity entity, MobEffectInstance instance) {
        return ApocItemAndProcHelper.addThrottledArmorEffect(entity, instance);
    }
}
