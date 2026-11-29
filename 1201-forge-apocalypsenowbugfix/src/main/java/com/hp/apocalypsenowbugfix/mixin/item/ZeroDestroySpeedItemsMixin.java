package com.hp.apocalypsenowbugfix.mixin.item;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.item.AplejuiceItem;
import net.mcreator.apocalypsenow.item.ApplejuiceboxItem;
import net.mcreator.apocalypsenow.item.BaseballballItem;
import net.mcreator.apocalypsenow.item.BeerItem;
import net.mcreator.apocalypsenow.item.CannedbeensItem;
import net.mcreator.apocalypsenow.item.CannedbeetrootItem;
import net.mcreator.apocalypsenow.item.CannedcarrotItem;
import net.mcreator.apocalypsenow.item.CannedchiliItem;
import net.mcreator.apocalypsenow.item.CannedcornItem;
import net.mcreator.apocalypsenow.item.CannedfishItem;
import net.mcreator.apocalypsenow.item.CannedfoodItem;
import net.mcreator.apocalypsenow.item.CannedmelonItem;
import net.mcreator.apocalypsenow.item.CannedporkItem;
import net.mcreator.apocalypsenow.item.CannedrabitsoubItem;
import net.mcreator.apocalypsenow.item.CannedsoupItem;
import net.mcreator.apocalypsenow.item.CannedstrawberryItem;
import net.mcreator.apocalypsenow.item.CannedtomatosItem;
import net.mcreator.apocalypsenow.item.CannedwaterItem;
import net.mcreator.apocalypsenow.item.Canteen44Item;
import net.mcreator.apocalypsenow.item.CheeseItem;
import net.mcreator.apocalypsenow.item.ChikenwingItem;
import net.mcreator.apocalypsenow.item.ChocolatebarItem;
import net.mcreator.apocalypsenow.item.ClimbingropewithhookItem;
import net.mcreator.apocalypsenow.item.Cocktelmolotov3Item;
import net.mcreator.apocalypsenow.item.CoffeItem;
import net.mcreator.apocalypsenow.item.CokeItem;
import net.mcreator.apocalypsenow.item.Coktelmolotov2Item;
import net.mcreator.apocalypsenow.item.CoktelmolotovvItem;
import net.mcreator.apocalypsenow.item.ContaminatedwaterItem;
import net.mcreator.apocalypsenow.item.CookedcanedfishItem;
import net.mcreator.apocalypsenow.item.CookedcannedbeensItem;
import net.mcreator.apocalypsenow.item.CookedcannedchilieItem;
import net.mcreator.apocalypsenow.item.CookedcannedfoodItem;
import net.mcreator.apocalypsenow.item.CookedcannedporkItem;
import net.mcreator.apocalypsenow.item.CookedcannedrabitsoupItem;
import net.mcreator.apocalypsenow.item.CookedcannedsoupItem;
import net.mcreator.apocalypsenow.item.CookedchikenwingItem;
import net.mcreator.apocalypsenow.item.DonoutItem;
import net.mcreator.apocalypsenow.item.DynamiteItem;
import net.mcreator.apocalypsenow.item.DynamiteRollItem;
import net.mcreator.apocalypsenow.item.EastereggItem;
import net.mcreator.apocalypsenow.item.GranolabarItem;
import net.mcreator.apocalypsenow.item.GrapejuiceItem;
import net.mcreator.apocalypsenow.item.GrapejuiceboxItem;
import net.mcreator.apocalypsenow.item.ImprovisedbombItem;
import net.mcreator.apocalypsenow.item.ImproviseddynamiterollItem;
import net.mcreator.apocalypsenow.item.ImprovisedgrenadeItem;
import net.mcreator.apocalypsenow.item.IroncanteenItem;
import net.mcreator.apocalypsenow.item.LettuceItem;
import net.mcreator.apocalypsenow.item.MREItem;
import net.mcreator.apocalypsenow.item.MilkItem;
import net.mcreator.apocalypsenow.item.NutrientbarItem;
import net.mcreator.apocalypsenow.item.OpencannedbeensItem;
import net.mcreator.apocalypsenow.item.OpencannedbeetrootItem;
import net.mcreator.apocalypsenow.item.OpencannedcarrotItem;
import net.mcreator.apocalypsenow.item.OpencannedchiliItem;
import net.mcreator.apocalypsenow.item.OpencannedcornItem;
import net.mcreator.apocalypsenow.item.OpencannedfishItem;
import net.mcreator.apocalypsenow.item.OpencannedfoodItem;
import net.mcreator.apocalypsenow.item.OpencannedmelonItem;
import net.mcreator.apocalypsenow.item.OpencannedporkItem;
import net.mcreator.apocalypsenow.item.OpencannedrabbitsoupItem;
import net.mcreator.apocalypsenow.item.OpencannedsoupItem;
import net.mcreator.apocalypsenow.item.OpencannedstrawberryItem;
import net.mcreator.apocalypsenow.item.OpencannedtomatosItem;
import net.mcreator.apocalypsenow.item.OrangeItem;
import net.mcreator.apocalypsenow.item.OrangejuiceItem;
import net.mcreator.apocalypsenow.item.OrangejuiceboxItem;
import net.mcreator.apocalypsenow.item.PeachejuiceItem;
import net.mcreator.apocalypsenow.item.PipebombItem;
import net.mcreator.apocalypsenow.item.PorpsiItem;
import net.mcreator.apocalypsenow.item.ShurikenItem;
import net.mcreator.apocalypsenow.item.SugarfreesodaItem;
import net.mcreator.apocalypsenow.item.TenisballItem;
import net.mcreator.apocalypsenow.item.ThrowableItem;
import net.mcreator.apocalypsenow.item.ThrowableknifeItem;
import net.mcreator.apocalypsenow.item.ThrowingaxeItem;
import net.mcreator.apocalypsenow.item.TomatoItem;
import net.mcreator.apocalypsenow.item.VodkaItem;
import net.mcreator.apocalypsenow.item.WaterItem;
import net.mcreator.apocalypsenow.item.WhiskyItem;
import net.mcreator.apocalypsenow.item.WineItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复全部 82 个物品类覆写 getDestroySpeed 返回 0.0F 导致手持时完全无法徒手挖掘方块的缺陷（MCR-62）。
 */
@Mixin({
        AplejuiceItem.class,
        ApplejuiceboxItem.class,
        BaseballballItem.class,
        BeerItem.class,
        CannedbeensItem.class,
        CannedbeetrootItem.class,
        CannedcarrotItem.class,
        CannedchiliItem.class,
        CannedcornItem.class,
        CannedfishItem.class,
        CannedfoodItem.class,
        CannedmelonItem.class,
        CannedporkItem.class,
        CannedrabitsoubItem.class,
        CannedsoupItem.class,
        CannedstrawberryItem.class,
        CannedtomatosItem.class,
        CannedwaterItem.class,
        Canteen44Item.class,
        CheeseItem.class,
        ChikenwingItem.class,
        ChocolatebarItem.class,
        ClimbingropewithhookItem.class,
        Cocktelmolotov3Item.class,
        CoffeItem.class,
        CokeItem.class,
        Coktelmolotov2Item.class,
        CoktelmolotovvItem.class,
        ContaminatedwaterItem.class,
        CookedcanedfishItem.class,
        CookedcannedbeensItem.class,
        CookedcannedchilieItem.class,
        CookedcannedfoodItem.class,
        CookedcannedporkItem.class,
        CookedcannedrabitsoupItem.class,
        CookedcannedsoupItem.class,
        CookedchikenwingItem.class,
        DonoutItem.class,
        DynamiteItem.class,
        DynamiteRollItem.class,
        EastereggItem.class,
        GranolabarItem.class,
        GrapejuiceItem.class,
        GrapejuiceboxItem.class,
        ImprovisedbombItem.class,
        ImproviseddynamiterollItem.class,
        ImprovisedgrenadeItem.class,
        IroncanteenItem.class,
        LettuceItem.class,
        MREItem.class,
        MilkItem.class,
        NutrientbarItem.class,
        OpencannedbeensItem.class,
        OpencannedbeetrootItem.class,
        OpencannedcarrotItem.class,
        OpencannedchiliItem.class,
        OpencannedcornItem.class,
        OpencannedfishItem.class,
        OpencannedfoodItem.class,
        OpencannedmelonItem.class,
        OpencannedporkItem.class,
        OpencannedrabbitsoupItem.class,
        OpencannedsoupItem.class,
        OpencannedstrawberryItem.class,
        OpencannedtomatosItem.class,
        OrangeItem.class,
        OrangejuiceItem.class,
        OrangejuiceboxItem.class,
        PeachejuiceItem.class,
        PipebombItem.class,
        PorpsiItem.class,
        ShurikenItem.class,
        SugarfreesodaItem.class,
        TenisballItem.class,
        ThrowableItem.class,
        ThrowableknifeItem.class,
        ThrowingaxeItem.class,
        TomatoItem.class,
        VodkaItem.class,
        WaterItem.class,
        WhiskyItem.class,
        WineItem.class
})
public abstract class ZeroDestroySpeedItemsMixin {

    @Inject(method = "getDestroySpeed", at = @At("HEAD"), cancellable = true)
    private void apocalypsenowbugfix$restoreVanillaDestroySpeed(ItemStack itemstack, BlockState blockstate, CallbackInfoReturnable<Float> cir) {
        if (ApocalypseNowBugFixConfig.isItemAndProcedureFixesEnabled()) {
            cir.setReturnValue(1.0F);
        }
    }
}
