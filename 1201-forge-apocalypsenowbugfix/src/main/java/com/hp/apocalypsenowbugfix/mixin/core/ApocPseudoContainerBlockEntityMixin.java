package com.hp.apocalypsenowbugfix.mixin.core;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocCoreHelper;
import net.mcreator.apocalypsenow.block.entity.BlackpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.BluepetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.BrownpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.CyanpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.GraypetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.GreenpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.LightbluepetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.LigthgraypetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.LimepetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MagentapetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.OrangepetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.PetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.PinkpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.PurplepetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.RainCollectorBlockEntity;
import net.mcreator.apocalypsenow.block.entity.RedpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.WhitepetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.YellowpetrolbarrelBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

/**
 * 彻底阻断 18 个无物品界面的伪容器（16 色油桶、原色油桶与雨水收集器）的物品自动输入输出（MCR-11），
 * 防止漏斗与物流管道向无界面方块实体吞入物品；同时配合 PseudoContainerMarker 让 getSlotsForFace 返回空数组。
 */
@Mixin({
        BlackpetrolbarrelBlockEntity.class,
        BluepetrolbarrelBlockEntity.class,
        BrownpetrolbarrelBlockEntity.class,
        CyanpetrolbarrelBlockEntity.class,
        GraypetrolbarrelBlockEntity.class,
        GreenpetrolbarrelBlockEntity.class,
        LightbluepetrolbarrelBlockEntity.class,
        LigthgraypetrolbarrelBlockEntity.class,
        LimepetrolbarrelBlockEntity.class,
        MagentapetrolbarrelBlockEntity.class,
        OrangepetrolbarrelBlockEntity.class,
        PetrolbarrelBlockEntity.class,
        PinkpetrolbarrelBlockEntity.class,
        PurplepetrolbarrelBlockEntity.class,
        RainCollectorBlockEntity.class,
        RedpetrolbarrelBlockEntity.class,
        WhitepetrolbarrelBlockEntity.class,
        YellowpetrolbarrelBlockEntity.class
})
public abstract class ApocPseudoContainerBlockEntityMixin implements ApocCoreHelper.PseudoContainerMarker {
    @Inject(
            method = "canPlaceItem(ILnet/minecraft/world/item/ItemStack;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void apocbugfix$denyPseudoCanPlaceItem(int index, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (ApocalypseNowBugFixConfig.isContainerAndBlockEntityFixesEnabled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = "canPlaceItemThroughFace(ILnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/Direction;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void apocbugfix$denyPseudoCanPlaceThroughFace(
            int index,
            ItemStack stack,
            @Nullable Direction direction,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (ApocalypseNowBugFixConfig.isContainerAndBlockEntityFixesEnabled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = "canTakeItemThroughFace(ILnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/Direction;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void apocbugfix$denyPseudoCanTakeThroughFace(
            int index,
            ItemStack stack,
            Direction direction,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (ApocalypseNowBugFixConfig.isContainerAndBlockEntityFixesEnabled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = "getCapability(Lnet/minecraftforge/common/capabilities/Capability;Lnet/minecraft/core/Direction;)Lnet/minecraftforge/common/util/LazyOptional;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private <T> void apocbugfix$denyPseudoItemHandlerCapability(
            Capability<T> capability,
            @Nullable Direction facing,
            CallbackInfoReturnable<LazyOptional<T>> cir
    ) {
        if (ApocalypseNowBugFixConfig.isContainerAndBlockEntityFixesEnabled()
                && capability == ForgeCapabilities.ITEM_HANDLER) {
            cir.setReturnValue(LazyOptional.empty());
        }
    }
}
