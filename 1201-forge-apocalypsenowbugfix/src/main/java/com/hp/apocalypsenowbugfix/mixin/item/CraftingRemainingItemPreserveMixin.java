package com.hp.apocalypsenowbugfix.mixin.item;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.item.BallpeenhammerItem;
import net.mcreator.apocalypsenow.item.CanopenerItem;
import net.mcreator.apocalypsenow.item.CleanbucketItem;
import net.mcreator.apocalypsenow.item.DrillItem;
import net.mcreator.apocalypsenow.item.FertilizerItem;
import net.mcreator.apocalypsenow.item.GardeningsawItem;
import net.mcreator.apocalypsenow.item.GardeningscissorsItem;
import net.mcreator.apocalypsenow.item.HammerItem;
import net.mcreator.apocalypsenow.item.HammerpremiunItem;
import net.mcreator.apocalypsenow.item.ImprovisedHammerItem;
import net.mcreator.apocalypsenow.item.MeathammerItem;
import net.mcreator.apocalypsenow.item.NeedleItem;
import net.mcreator.apocalypsenow.item.RubberhammerItem;
import net.mcreator.apocalypsenow.item.SawItem;
import net.mcreator.apocalypsenow.item.ScissorsItem;
import net.mcreator.apocalypsenow.item.ScissorstItem;
import net.mcreator.apocalypsenow.item.ScrewdriverItem;
import net.mcreator.apocalypsenow.item.SledgeHammerItem;
import net.mcreator.apocalypsenow.item.SledgehammerrItem;
import net.mcreator.apocalypsenow.item.SoapItem;
import net.mcreator.apocalypsenow.item.SyringeItem;
import net.mcreator.apocalypsenow.item.TowelItem;
import net.mcreator.apocalypsenow.item.WoodhammerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复全部 23 个合成保留物品在 getCraftingRemainingItem 中构造白板 new ItemStack(this)
 * 导致附魔、自定义命名与 NBT 全部丢失且无视 Unbreakable 标签的缺陷（MCR-66）。
 */
@Mixin({
        BallpeenhammerItem.class,
        CanopenerItem.class,
        CleanbucketItem.class,
        DrillItem.class,
        FertilizerItem.class,
        GardeningsawItem.class,
        GardeningscissorsItem.class,
        HammerItem.class,
        HammerpremiunItem.class,
        ImprovisedHammerItem.class,
        MeathammerItem.class,
        NeedleItem.class,
        RubberhammerItem.class,
        SawItem.class,
        ScissorsItem.class,
        ScissorstItem.class,
        ScrewdriverItem.class,
        SledgeHammerItem.class,
        SledgehammerrItem.class,
        SoapItem.class,
        SyringeItem.class,
        TowelItem.class,
        WoodhammerItem.class
})
public abstract class CraftingRemainingItemPreserveMixin {

    @Inject(method = "getCraftingRemainingItem", at = @At("HEAD"), cancellable = true, remap = false)
    private void apocalypsenowbugfix$preserveCraftingRemainingItem(ItemStack itemstack, CallbackInfoReturnable<ItemStack> cir) {
        if (!ApocalypseNowBugFixConfig.isItemAndProcedureFixesEnabled()) {
            return;
        }
        cir.setReturnValue(ApocItemAndProcHelper.getPreservedCraftingRemainingItem((Item) (Object) this, itemstack));
    }
}
