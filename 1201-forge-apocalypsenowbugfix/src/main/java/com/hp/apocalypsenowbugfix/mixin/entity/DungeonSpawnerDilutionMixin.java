package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.entity.Runner34Entity;
import net.mcreator.apocalypsenow.entity.Runner35Entity;
import net.mcreator.apocalypsenow.entity.Runner36Entity;
import net.mcreator.apocalypsenow.entity.Runner37Entity;
import net.mcreator.apocalypsenow.entity.Runner38Entity;
import net.mcreator.apocalypsenow.entity.Runner39Entity;
import net.mcreator.apocalypsenow.entity.Runner40Entity;
import net.mcreator.apocalypsenow.entity.Runner41Entity;
import net.mcreator.apocalypsenow.entity.Runner42Entity;
import net.mcreator.apocalypsenow.entity.Runner43Entity;
import net.mcreator.apocalypsenow.entity.Runner44Entity;
import net.mcreator.apocalypsenow.entity.Runner45Entity;
import net.mcreator.apocalypsenow.entity.Runner46Entity;
import net.mcreator.apocalypsenow.entity.Runner47Entity;
import net.mcreator.apocalypsenow.entity.Runner48Entity;
import net.mcreator.apocalypsenow.entity.Runner49Entity;
import net.mcreator.apocalypsenow.entity.Runner50Entity;
import net.mcreator.apocalypsenow.entity.Runner51Entity;
import net.mcreator.apocalypsenow.entity.Runner52Entity;
import net.mcreator.apocalypsenow.entity.Runner53Entity;
import net.mcreator.apocalypsenow.entity.Runner54Entity;
import net.mcreator.apocalypsenow.entity.Runner55Entity;
import net.mcreator.apocalypsenow.entity.Walker10Entity;
import net.mcreator.apocalypsenow.entity.Walker11Entity;
import net.mcreator.apocalypsenow.entity.Walker12Entity;
import net.mcreator.apocalypsenow.entity.Walker13Entity;
import net.mcreator.apocalypsenow.entity.Walker14Entity;
import net.mcreator.apocalypsenow.entity.Walker15Entity;
import net.mcreator.apocalypsenow.entity.Walker16Entity;
import net.mcreator.apocalypsenow.entity.Walker17Entity;
import net.mcreator.apocalypsenow.entity.Walker18Entity;
import net.mcreator.apocalypsenow.entity.Walker19Entity;
import net.mcreator.apocalypsenow.entity.Walker1Entity;
import net.mcreator.apocalypsenow.entity.Walker20Entity;
import net.mcreator.apocalypsenow.entity.Walker21Entity;
import net.mcreator.apocalypsenow.entity.Walker22Entity;
import net.mcreator.apocalypsenow.entity.Walker23Entity;
import net.mcreator.apocalypsenow.entity.Walker24Entity;
import net.mcreator.apocalypsenow.entity.Walker25Entity;
import net.mcreator.apocalypsenow.entity.Walker26Entity;
import net.mcreator.apocalypsenow.entity.Walker27Entity;
import net.mcreator.apocalypsenow.entity.Walker28Entity;
import net.mcreator.apocalypsenow.entity.Walker29Entity;
import net.mcreator.apocalypsenow.entity.Walker2Entity;
import net.mcreator.apocalypsenow.entity.Walker30Entity;
import net.mcreator.apocalypsenow.entity.Walker31Entity;
import net.mcreator.apocalypsenow.entity.Walker32Entity;
import net.mcreator.apocalypsenow.entity.Walker33Entity;
import net.mcreator.apocalypsenow.entity.Walker3Entity;
import net.mcreator.apocalypsenow.entity.Walker4Entity;
import net.mcreator.apocalypsenow.entity.Walker5Entity;
import net.mcreator.apocalypsenow.entity.Walker6Entity;
import net.mcreator.apocalypsenow.entity.Walker7Entity;
import net.mcreator.apocalypsenow.entity.Walker8Entity;
import net.mcreator.apocalypsenow.entity.Walker9Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * 拦截 Walker1~33 与 Runner34~55 共 55 个僵尸向原版地牢刷怪笼注入 9,900 总权重，
 * 按配置将其收敛至合理范围，防止原版地牢刷怪笼被稀释至 3.88%（MCR-14 / MCR-15）。
 */
@Mixin({
        Walker1Entity.class, Walker2Entity.class, Walker3Entity.class, Walker4Entity.class, Walker5Entity.class,
        Walker6Entity.class, Walker7Entity.class, Walker8Entity.class, Walker9Entity.class, Walker10Entity.class,
        Walker11Entity.class, Walker12Entity.class, Walker13Entity.class, Walker14Entity.class, Walker15Entity.class,
        Walker16Entity.class, Walker17Entity.class, Walker18Entity.class, Walker19Entity.class, Walker20Entity.class,
        Walker21Entity.class, Walker22Entity.class, Walker23Entity.class, Walker24Entity.class, Walker25Entity.class,
        Walker26Entity.class, Walker27Entity.class, Walker28Entity.class, Walker29Entity.class, Walker30Entity.class,
        Walker31Entity.class, Walker32Entity.class, Walker33Entity.class,
        Runner34Entity.class, Runner35Entity.class, Runner36Entity.class, Runner37Entity.class, Runner38Entity.class,
        Runner39Entity.class, Runner40Entity.class, Runner41Entity.class, Runner42Entity.class, Runner43Entity.class,
        Runner44Entity.class, Runner45Entity.class, Runner46Entity.class, Runner47Entity.class, Runner48Entity.class,
        Runner49Entity.class, Runner50Entity.class, Runner51Entity.class, Runner52Entity.class, Runner53Entity.class,
        Runner54Entity.class, Runner55Entity.class
})
public class DungeonSpawnerDilutionMixin {
    @ModifyArg(
            method = "init",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/common/DungeonHooks;addDungeonMob(Lnet/minecraft/world/entity/EntityType;I)F",
                    remap = false
            ),
            index = 1,
            remap = false
    )
    private static int apocbugfix$reduceDungeonMobWeight(int originalWeight) {
        return ApocEntityHelper.adjustDungeonMobWeight(originalWeight);
    }
}
