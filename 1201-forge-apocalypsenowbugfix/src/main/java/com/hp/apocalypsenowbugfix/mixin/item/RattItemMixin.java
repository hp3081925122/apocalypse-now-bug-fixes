package com.hp.apocalypsenowbugfix.mixin.item;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.item.RattItem;
import net.mcreator.apocalypsenow.procedures.ContaminatedwaterPlayerFinishesUsingItemProcedure;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复生老鼠（RattItem）将食物中毒回调错挂在 releaseUsing 而非 finishUsingItem 的缺陷：
 * 半吃松手不再中毒，完整吃完后才触发中毒效果。
 */
@Mixin(RattItem.class)
public abstract class RattItemMixin extends Item {

    protected RattItemMixin(Properties properties) {
        super(properties);
    }

    @Inject(method = "releaseUsing", at = @At("HEAD"), cancellable = true)
    private void apocalypsenowbugfix$cancelPoisonOnHalfEat(ItemStack itemstack, Level world, LivingEntity entity, int time, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isItemAndProcedureFixesEnabled()) {
            ci.cancel();
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack itemstack, Level world, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(itemstack, world, entity);
        if (ApocalypseNowBugFixConfig.isItemAndProcedureFixesEnabled() && !world.isClientSide()) {
            ContaminatedwaterPlayerFinishesUsingItemProcedure.execute(entity);
        }
        return result;
    }
}
