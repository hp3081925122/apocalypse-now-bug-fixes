package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.procedures.EmptybloodbagRightclickedProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复空血袋先消耗归零再给空气加冷却与双端扣物/抽血问题（MCR-23/35）。
 */
@Mixin(EmptybloodbagRightclickedProcedure.class)
public abstract class EmptyBloodBagProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$intercept(LevelAccessor world, Entity entity, ItemStack itemstack, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isMedicalPotionAndCombatFixesEnabled()) {
            ApocItemAndProcHelper.handleEmptyBloodBag(world, entity, itemstack);
            ci.cancel();
        }
    }
}
