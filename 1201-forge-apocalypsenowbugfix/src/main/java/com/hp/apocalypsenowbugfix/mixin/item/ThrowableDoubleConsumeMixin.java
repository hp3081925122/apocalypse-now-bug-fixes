package com.hp.apocalypsenowbugfix.mixin.item;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.item.BaseballballItem;
import net.mcreator.apocalypsenow.item.EastereggItem;
import net.mcreator.apocalypsenow.item.TenisballItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Consumer;

/**
 * 修复 3 个 1 耐久投掷物（棒球、彩蛋、网球）在 releaseUsing 中同时扣自身耐久与弹药栈导致单次投掷双倍消耗的缺陷（MCR-23）。
 */
@Mixin({
        BaseballballItem.class,
        EastereggItem.class,
        TenisballItem.class
})
public abstract class ThrowableDoubleConsumeMixin {

    @Redirect(
            method = "releaseUsing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V"
            )
    )
    private void apocalypsenowbugfix$skipDuplicateSelfHurt(ItemStack stack, int amount, LivingEntity entity, Consumer<LivingEntity> onBroken) {
        if (!ApocalypseNowBugFixConfig.isItemAndProcedureFixesEnabled()) {
            stack.hurtAndBreak(amount, entity, onBroken);
        }
    }
}
