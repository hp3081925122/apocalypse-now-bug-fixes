package com.hp.apocalypsenowbugfix.mixin.entity;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocEntityHelper;
import net.minecraft.world.entity.monster.Monster;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 阻止 3 个空投箱与 10 个幸存者在和平模式下被瞬间清除，彻底消除和平模式刷删死循环（MCR-14）。
 */
@Mixin(Monster.class)
public class MonsterPeacefulDespawnMixin {
    @Inject(method = "shouldDespawnInPeaceful", at = @At("HEAD"), cancellable = true)
    private void apocbugfix$keepDropboxesAndSurvivorsInPeaceful(CallbackInfoReturnable<Boolean> cir) {
        if (ApocalypseNowBugFixConfig.isEntitySpawningAndAiFixesEnabled()
                && ApocEntityHelper.shouldKeepInPeaceful((Monster) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
