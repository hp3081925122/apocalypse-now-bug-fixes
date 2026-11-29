package com.hp.apocalypsenowbugfix.mixin.item;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.item.ChainsawItem;
import net.mcreator.apocalypsenow.item.FireextinguisherItem;
import net.mcreator.apocalypsenow.item.HalliganbarItem;
import net.mcreator.apocalypsenow.item.PhosphorItem;
import net.mcreator.apocalypsenow.item.SurvivalshovelItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 5 个特殊工具类在 hurtEnemy 中错将受击目标（entity）而非攻击者（sourceentity）传入 hurtAndBreak 的缺陷（MCR-23）。
 */
@Mixin({
        ChainsawItem.class,
        FireextinguisherItem.class,
        HalliganbarItem.class,
        PhosphorItem.class,
        SurvivalshovelItem.class
})
public abstract class ToolHurtEnemyTargetMixin {

    @Inject(method = "hurtEnemy", at = @At("HEAD"), cancellable = true)
    private void apocalypsenowbugfix$hurtAttackerDurability(ItemStack itemstack, LivingEntity entity, LivingEntity sourceentity, CallbackInfoReturnable<Boolean> cir) {
        if (!ApocalypseNowBugFixConfig.isItemAndProcedureFixesEnabled()) {
            return;
        }
        if (sourceentity != null) {
            itemstack.hurtAndBreak(2, sourceentity, attacker -> attacker.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        }
        cir.setReturnValue(true);
    }
}
