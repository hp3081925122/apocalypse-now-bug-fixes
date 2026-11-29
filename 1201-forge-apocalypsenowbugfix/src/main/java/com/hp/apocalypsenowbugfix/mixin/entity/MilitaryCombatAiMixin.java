package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.mcreator.apocalypsenow.entity.Military01Entity;
import net.mcreator.apocalypsenow.entity.Military02Entity;
import net.mcreator.apocalypsenow.entity.MilitaryMedicEntity;
import net.minecraft.world.entity.monster.Monster;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为友军军人（Military01、Military02、MilitaryMedic）补齐缺失的近战攻击与受击反击 AI（MCR-17）。
 */
@Mixin({Military01Entity.class, Military02Entity.class, MilitaryMedicEntity.class})
public class MilitaryCombatAiMixin {
    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void apocbugfix$addMilitaryCombatGoals(CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isMilitaryNpcAiFixEnabled()) {
            ApocEntityHelper.addMilitaryCombatGoals((Monster) (Object) this);
        }
    }
}
