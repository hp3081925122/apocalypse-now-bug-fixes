package com.hp.apocalypsenowbugfix.mixin.core;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocCoreHelper;
import net.mcreator.apocalypsenow.block.entity.AcaciaPlanksStashBlockEntity;
import net.mcreator.apocalypsenow.block.entity.AcaciacrateBlockEntity;
import net.mcreator.apocalypsenow.block.entity.BirchPlanksStashBlockEntity;
import net.mcreator.apocalypsenow.block.entity.BirchcrateBlockEntity;
import net.mcreator.apocalypsenow.block.entity.BlackpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.BluepetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.BrownpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.CarboardboxBlockEntity;
import net.mcreator.apocalypsenow.block.entity.CherryPlanksStashBlockEntity;
import net.mcreator.apocalypsenow.block.entity.CherrycrateBlockEntity;
import net.mcreator.apocalypsenow.block.entity.CokevendingmachineBlockEntity;
import net.mcreator.apocalypsenow.block.entity.CorpseclothBlockEntity;
import net.mcreator.apocalypsenow.block.entity.CorpsesackBlockEntity;
import net.mcreator.apocalypsenow.block.entity.CyanpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.DarkPlanksStashBlockEntity;
import net.mcreator.apocalypsenow.block.entity.DarkcrateBlockEntity;
import net.mcreator.apocalypsenow.block.entity.DesertmilitarystorageBlockEntity;
import net.mcreator.apocalypsenow.block.entity.EmptymarketshelvesBlockEntity;
import net.mcreator.apocalypsenow.block.entity.GraypetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.GreenpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.IceBlockEntity;
import net.mcreator.apocalypsenow.block.entity.IroncrateBlockEntity;
import net.mcreator.apocalypsenow.block.entity.IronlockerBlockEntity;
import net.mcreator.apocalypsenow.block.entity.IronsafeBlockEntity;
import net.mcreator.apocalypsenow.block.entity.JunglePlanksStashBlockEntity;
import net.mcreator.apocalypsenow.block.entity.JunglecrateBlockEntity;
import net.mcreator.apocalypsenow.block.entity.LargeshelvesBlockEntity;
import net.mcreator.apocalypsenow.block.entity.LargeshelvesfillBlockEntity;
import net.mcreator.apocalypsenow.block.entity.LightbluepetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.LigthgraypetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.LimepetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MagazineBoxesBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MagentapetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MangrovePlanksStashBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MangrovecrateBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MarketfridgeBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MarketshelvesBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MechanicsToolChestBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MedicalBoxBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MedicalStorageBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MedicineboxesBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MetalShelvesBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MetalShevelstwoBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MetalshelvesfiveBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MetalshelvesoneBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MetalshelvesthreeBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MetelshelvesfourBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MilitaryboxBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MilitarystorageBlockEntity;
import net.mcreator.apocalypsenow.block.entity.OakPlanksStashBlockEntity;
import net.mcreator.apocalypsenow.block.entity.OrangepetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.PalletStorageBlockEntity;
import net.mcreator.apocalypsenow.block.entity.PetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.PinkpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.PorpsivendingmachineBlockEntity;
import net.mcreator.apocalypsenow.block.entity.PurplepetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.RainCollectorBlockEntity;
import net.mcreator.apocalypsenow.block.entity.RedpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.SedexboxBlockEntity;
import net.mcreator.apocalypsenow.block.entity.SprucePlanksStashBlockEntity;
import net.mcreator.apocalypsenow.block.entity.SprucecrateBlockEntity;
import net.mcreator.apocalypsenow.block.entity.Trashcan1BlockEntity;
import net.mcreator.apocalypsenow.block.entity.TrashcanBlockEntity;
import net.mcreator.apocalypsenow.block.entity.TrashcannBlockEntity;
import net.mcreator.apocalypsenow.block.entity.WashingmachineBlockEntity;
import net.mcreator.apocalypsenow.block.entity.WhitepetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.WoodencrateBlockEntity;
import net.mcreator.apocalypsenow.block.entity.YellowpetrolbarrelBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 统一修复 Apocalypse Now 全部 68 个方块实体的共性缺陷（MCR-11/MCR-43）：
 * 1. 实现 ManagedCapHolder 接口，随 BaseContainerBlockEntity#invalidateCaps 释放全部 handlers 能力句柄；
 * 2. 以共享缓存 int[] 替代 getSlotsForFace 每次分配的 IntStream.range().toArray()（伪容器统一返回空数组）；
 * 3. 将硬编码的 getDefaultName/getDisplayName 替换为标准可翻译键 container.apocalypsenow.<id>，同时尊重玩家自定义命名。
 */
@Mixin({
        AcaciacrateBlockEntity.class,
        AcaciaPlanksStashBlockEntity.class,
        BirchcrateBlockEntity.class,
        BirchPlanksStashBlockEntity.class,
        BlackpetrolbarrelBlockEntity.class,
        BluepetrolbarrelBlockEntity.class,
        BrownpetrolbarrelBlockEntity.class,
        CarboardboxBlockEntity.class,
        CherrycrateBlockEntity.class,
        CherryPlanksStashBlockEntity.class,
        CokevendingmachineBlockEntity.class,
        CorpseclothBlockEntity.class,
        CorpsesackBlockEntity.class,
        CyanpetrolbarrelBlockEntity.class,
        DarkcrateBlockEntity.class,
        DarkPlanksStashBlockEntity.class,
        DesertmilitarystorageBlockEntity.class,
        EmptymarketshelvesBlockEntity.class,
        GraypetrolbarrelBlockEntity.class,
        GreenpetrolbarrelBlockEntity.class,
        IceBlockEntity.class,
        IroncrateBlockEntity.class,
        IronlockerBlockEntity.class,
        IronsafeBlockEntity.class,
        JunglecrateBlockEntity.class,
        JunglePlanksStashBlockEntity.class,
        LargeshelvesBlockEntity.class,
        LargeshelvesfillBlockEntity.class,
        LightbluepetrolbarrelBlockEntity.class,
        LigthgraypetrolbarrelBlockEntity.class,
        LimepetrolbarrelBlockEntity.class,
        MagazineBoxesBlockEntity.class,
        MagentapetrolbarrelBlockEntity.class,
        MangrovecrateBlockEntity.class,
        MangrovePlanksStashBlockEntity.class,
        MarketfridgeBlockEntity.class,
        MarketshelvesBlockEntity.class,
        MechanicsToolChestBlockEntity.class,
        MedicalBoxBlockEntity.class,
        MedicalStorageBlockEntity.class,
        MedicineboxesBlockEntity.class,
        MetalShelvesBlockEntity.class,
        MetalshelvesfiveBlockEntity.class,
        MetalshelvesoneBlockEntity.class,
        MetalshelvesthreeBlockEntity.class,
        MetalShevelstwoBlockEntity.class,
        MetelshelvesfourBlockEntity.class,
        MilitaryboxBlockEntity.class,
        MilitarystorageBlockEntity.class,
        OakPlanksStashBlockEntity.class,
        OrangepetrolbarrelBlockEntity.class,
        PalletStorageBlockEntity.class,
        PetrolbarrelBlockEntity.class,
        PinkpetrolbarrelBlockEntity.class,
        PorpsivendingmachineBlockEntity.class,
        PurplepetrolbarrelBlockEntity.class,
        RainCollectorBlockEntity.class,
        RedpetrolbarrelBlockEntity.class,
        SedexboxBlockEntity.class,
        SprucecrateBlockEntity.class,
        SprucePlanksStashBlockEntity.class,
        Trashcan1BlockEntity.class,
        TrashcanBlockEntity.class,
        TrashcannBlockEntity.class,
        WashingmachineBlockEntity.class,
        WhitepetrolbarrelBlockEntity.class,
        WoodencrateBlockEntity.class,
        YellowpetrolbarrelBlockEntity.class
})
public abstract class ApocBlockEntityCommonMixin implements ApocCoreHelper.ManagedCapHolder {
    @Shadow(remap = false)
    @Final
    private LazyOptional<? extends IItemHandler>[] handlers;

    @Override
    public void apocbugfix$invalidateExtraCaps() {
        ApocCoreHelper.invalidateHandlers(this.handlers);
    }

    @Inject(
            method = "getSlotsForFace(Lnet/minecraft/core/Direction;)[I",
            at = @At("HEAD"),
            cancellable = true
    )
    private void apocbugfix$returnCachedSlotsForFace(Direction side, CallbackInfoReturnable<int[]> cir) {
        if (!ApocalypseNowBugFixConfig.isContainerAndBlockEntityFixesEnabled()) {
            return;
        }
        int size = ((Container) (Object) this).getContainerSize();
        cir.setReturnValue(ApocCoreHelper.getSlotsForContainer(this, size));
    }

    @Inject(
            method = "getDefaultName()Lnet/minecraft/network/chat/Component;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void apocbugfix$localizeDefaultName(CallbackInfoReturnable<Component> cir) {
        if (!ApocalypseNowBugFixConfig.isClientLocalizationEnabled()) {
            return;
        }
        Component localized = ApocCoreHelper.getLocalizedContainerName((BlockEntity) (Object) this);
        if (localized != null) {
            cir.setReturnValue(localized);
        }
    }

    @Inject(
            method = "getDisplayName()Lnet/minecraft/network/chat/Component;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void apocbugfix$localizeDisplayName(CallbackInfoReturnable<Component> cir) {
        if (!ApocalypseNowBugFixConfig.isClientLocalizationEnabled()) {
            return;
        }
        BaseContainerBlockEntity self = (BaseContainerBlockEntity) (Object) this;
        Component customName = self.getCustomName();
        if (customName != null) {
            cir.setReturnValue(customName);
            return;
        }
        Component localized = ApocCoreHelper.getLocalizedContainerName(self);
        if (localized != null) {
            cir.setReturnValue(localized);
        }
    }
}
