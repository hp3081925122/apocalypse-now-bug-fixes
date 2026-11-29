package com.hp.apocalypsenowbugfix.mixin.item;

import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.item.AdrenalineItem;
import net.mcreator.apocalypsenow.item.AdrenalinepotItem;
import net.mcreator.apocalypsenow.item.AntibioticsItem;
import net.mcreator.apocalypsenow.item.BandageItem;
import net.mcreator.apocalypsenow.item.BaseballbatwiredItem;
import net.mcreator.apocalypsenow.item.BaseballbatwithNailsItem;
import net.mcreator.apocalypsenow.item.BaseballbatwithironItem;
import net.mcreator.apocalypsenow.item.BaseballbatwithsawItem;
import net.mcreator.apocalypsenow.item.BloodbagItem;
import net.mcreator.apocalypsenow.item.BloodsyringeItem;
import net.mcreator.apocalypsenow.item.BraziliantagItem;
import net.mcreator.apocalypsenow.item.BritishtagItem;
import net.mcreator.apocalypsenow.item.CanadatagItem;
import net.mcreator.apocalypsenow.item.CanopenerItem;
import net.mcreator.apocalypsenow.item.ChainsawbatItem;
import net.mcreator.apocalypsenow.item.ChinatagItem;
import net.mcreator.apocalypsenow.item.ChlorineDioxedItem;
import net.mcreator.apocalypsenow.item.CigaretteItem;
import net.mcreator.apocalypsenow.item.CleanragsItem;
import net.mcreator.apocalypsenow.item.ClubwithsawItem;
import net.mcreator.apocalypsenow.item.ComicallyLargeSpoonItem;
import net.mcreator.apocalypsenow.item.ComicbookItem;
import net.mcreator.apocalypsenow.item.EletricalbaseballbatItem;
import net.mcreator.apocalypsenow.item.EletricalclubItem;
import net.mcreator.apocalypsenow.item.EletricalcombataxeItem;
import net.mcreator.apocalypsenow.item.EletricalmacheteItem;
import net.mcreator.apocalypsenow.item.EletricaltaticalmaceItem;
import net.mcreator.apocalypsenow.item.EletricmodulekatanaItem;
import net.mcreator.apocalypsenow.item.EmptybloodbagItem;
import net.mcreator.apocalypsenow.item.FantasybookItem;
import net.mcreator.apocalypsenow.item.FireModuleKatanaItem;
import net.mcreator.apocalypsenow.item.FiremodulecombataxeItem;
import net.mcreator.apocalypsenow.item.FiremodulemacheteItem;
import net.mcreator.apocalypsenow.item.FlamemoduleironbaseballbatItem;
import net.mcreator.apocalypsenow.item.FurnitureWrenchItem;
import net.mcreator.apocalypsenow.item.GPNVG18HELMETItem;
import net.mcreator.apocalypsenow.item.GasmaskItem;
import net.mcreator.apocalypsenow.item.GasmaskhelmetItem;
import net.mcreator.apocalypsenow.item.HandlegrippItem;
import net.mcreator.apocalypsenow.item.HighqualitycigarettesItem;
import net.mcreator.apocalypsenow.item.HighqualitycigarretItem;
import net.mcreator.apocalypsenow.item.HockeyItem;
import net.mcreator.apocalypsenow.item.HomemadeantibioticsItem;
import net.mcreator.apocalypsenow.item.HydrochloricacidItem;
import net.mcreator.apocalypsenow.item.IronbaseballbatwithspikesItem;
import net.mcreator.apocalypsenow.item.IronclubItem;
import net.mcreator.apocalypsenow.item.ItaliantagItem;
import net.mcreator.apocalypsenow.item.JagdkommandoknifeItem;
import net.mcreator.apocalypsenow.item.JapantagItem;
import net.mcreator.apocalypsenow.item.LaminatedironbaseballbatItem;
import net.mcreator.apocalypsenow.item.MagazineItem;
import net.mcreator.apocalypsenow.item.MedicalkitItem;
import net.mcreator.apocalypsenow.item.MediumqualitycigaretteItem;
import net.mcreator.apocalypsenow.item.MediumqualitycigarettesItem;
import net.mcreator.apocalypsenow.item.MexicotagItem;
import net.mcreator.apocalypsenow.item.MilitaryRadioItem;
import net.mcreator.apocalypsenow.item.Mo4gasmaskfaceadaptationItem;
import net.mcreator.apocalypsenow.item.Mo4gasmaskfaceadaptationforestcamoItem;
import net.mcreator.apocalypsenow.item.Mo4gasmaskfaceadaptationmudcamoItem;
import net.mcreator.apocalypsenow.item.MorphineItem;
import net.mcreator.apocalypsenow.item.MorphinepotItem;
import net.mcreator.apocalypsenow.item.NailItem;
import net.mcreator.apocalypsenow.item.NailedclubItem;
import net.mcreator.apocalypsenow.item.NailedcricketbatItem;
import net.mcreator.apocalypsenow.item.NailedtablelegItem;
import net.mcreator.apocalypsenow.item.NewspaperItem;
import net.mcreator.apocalypsenow.item.NovelbookItem;
import net.mcreator.apocalypsenow.item.OrangevisorgasmaskItem;
import net.mcreator.apocalypsenow.item.PBFHamstergasmaskItem;
import net.mcreator.apocalypsenow.item.PainKillersItem;
import net.mcreator.apocalypsenow.item.Pkm4gasmaskItem;
import net.mcreator.apocalypsenow.item.PlankwithnailsItem;
import net.mcreator.apocalypsenow.item.PurificationtabletsItem;
import net.mcreator.apocalypsenow.item.ROURespiratorItem;
import net.mcreator.apocalypsenow.item.RadioItem;
import net.mcreator.apocalypsenow.item.RagsItem;
import net.mcreator.apocalypsenow.item.ReiforcedregboxingglovesItem;
import net.mcreator.apocalypsenow.item.RubberduckItem;
import net.mcreator.apocalypsenow.item.RussiantagItem;
import net.mcreator.apocalypsenow.item.SalineItem;
import net.mcreator.apocalypsenow.item.ScifibookItem;
import net.mcreator.apocalypsenow.item.ShockbastonItem;
import net.mcreator.apocalypsenow.item.SliptItem;
import net.mcreator.apocalypsenow.item.SoldierItem;
import net.mcreator.apocalypsenow.item.SpecOpsItem;
import net.mcreator.apocalypsenow.item.StringandneedleItem;
import net.mcreator.apocalypsenow.item.SulfuricacidItem;
import net.mcreator.apocalypsenow.item.SuturekitItem;
import net.mcreator.apocalypsenow.item.SyringeItem;
import net.mcreator.apocalypsenow.item.TaserItem;
import net.mcreator.apocalypsenow.item.ToxicingasmaskItem;
import net.mcreator.apocalypsenow.item.TrashItem;
import net.mcreator.apocalypsenow.item.TrashblueItem;
import net.mcreator.apocalypsenow.item.UngasmaskhelmetItem;
import net.mcreator.apocalypsenow.item.UsatagItem;
import net.mcreator.apocalypsenow.item.WalletItem;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 将全部 96 个物品类（84 个顶层类与 12 个护甲内部类）appendHoverText 中的硬编码英文提示转为标准可翻译键（MCR-43）。
 */
@Mixin({
        AdrenalineItem.class,
        AdrenalinepotItem.class,
        AntibioticsItem.class,
        BandageItem.class,
        BaseballbatwiredItem.class,
        BaseballbatwithNailsItem.class,
        BaseballbatwithironItem.class,
        BaseballbatwithsawItem.class,
        BloodbagItem.class,
        BloodsyringeItem.class,
        BraziliantagItem.class,
        BritishtagItem.class,
        CanadatagItem.class,
        CanopenerItem.class,
        ChainsawbatItem.class,
        ChinatagItem.class,
        ChlorineDioxedItem.class,
        CigaretteItem.class,
        CleanragsItem.class,
        ClubwithsawItem.class,
        ComicallyLargeSpoonItem.class,
        ComicbookItem.class,
        EletricalbaseballbatItem.class,
        EletricalclubItem.class,
        EletricalcombataxeItem.class,
        EletricalmacheteItem.class,
        EletricaltaticalmaceItem.class,
        EletricmodulekatanaItem.class,
        EmptybloodbagItem.class,
        FantasybookItem.class,
        FireModuleKatanaItem.class,
        FiremodulecombataxeItem.class,
        FiremodulemacheteItem.class,
        FlamemoduleironbaseballbatItem.class,
        FurnitureWrenchItem.class,
        GPNVG18HELMETItem.Helmet.class,
        GasmaskItem.Helmet.class,
        GasmaskhelmetItem.Helmet.class,
        HandlegrippItem.class,
        HighqualitycigarettesItem.class,
        HighqualitycigarretItem.class,
        HockeyItem.Boots.class,
        HomemadeantibioticsItem.class,
        HydrochloricacidItem.class,
        IronbaseballbatwithspikesItem.class,
        IronclubItem.class,
        ItaliantagItem.class,
        JagdkommandoknifeItem.class,
        JapantagItem.class,
        LaminatedironbaseballbatItem.class,
        MagazineItem.class,
        MedicalkitItem.class,
        MediumqualitycigaretteItem.class,
        MediumqualitycigarettesItem.class,
        MexicotagItem.class,
        MilitaryRadioItem.class,
        Mo4gasmaskfaceadaptationItem.class,
        Mo4gasmaskfaceadaptationforestcamoItem.class,
        Mo4gasmaskfaceadaptationmudcamoItem.class,
        MorphineItem.class,
        MorphinepotItem.class,
        NailItem.class,
        NailedclubItem.class,
        NailedcricketbatItem.class,
        NailedtablelegItem.class,
        NewspaperItem.class,
        NovelbookItem.class,
        OrangevisorgasmaskItem.Helmet.class,
        PBFHamstergasmaskItem.Helmet.class,
        PainKillersItem.class,
        Pkm4gasmaskItem.Helmet.class,
        PlankwithnailsItem.class,
        PurificationtabletsItem.class,
        ROURespiratorItem.Helmet.class,
        RadioItem.class,
        RagsItem.class,
        ReiforcedregboxingglovesItem.class,
        RubberduckItem.class,
        RussiantagItem.class,
        SalineItem.class,
        ScifibookItem.class,
        ShockbastonItem.class,
        SliptItem.class,
        SoldierItem.Helmet.class,
        SpecOpsItem.Helmet.class,
        StringandneedleItem.class,
        SulfuricacidItem.class,
        SuturekitItem.class,
        SyringeItem.class,
        TaserItem.class,
        ToxicingasmaskItem.Helmet.class,
        TrashItem.class,
        TrashblueItem.class,
        UngasmaskhelmetItem.Helmet.class,
        UsatagItem.class,
        WalletItem.class
})
public abstract class ItemLiteralTooltipLocalizationMixin {

    @Redirect(
            method = "appendHoverText",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"
            )
    )
    private MutableComponent apocalypsenowbugfix$localizeItemTooltip(String literal) {
        return ApocItemAndProcHelper.localizeTooltip(literal);
    }
}
