package com.hp.apocalypsenowbugfix.mixin.core;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocCoreHelper;
import net.mcreator.apocalypsenow.world.inventory.AlicepackGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.CardboardGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.CorpseclothguiMenu;
import net.mcreator.apocalypsenow.world.inventory.CorpsesackGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.CrateGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.HiddenstashplanksGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.IceGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.IronlockerboxguiMenu;
import net.mcreator.apocalypsenow.world.inventory.IronsafeboxGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.LargeshelvesGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.MagazineboxesGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.MarketfridgeGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.MarketshelvesGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.MechanicstoolchestguiMenu;
import net.mcreator.apocalypsenow.world.inventory.MedicalcrateGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.MedicalcrateboxGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.MedicineboxesGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.MilitarycrateGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.MilitarystorageGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.PalletstorageguiMenu;
import net.mcreator.apocalypsenow.world.inventory.SedexGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.SuplyshelvesGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.SuplyshelvesboxGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.TrashGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.TrashcanguiMenu;
import net.mcreator.apocalypsenow.world.inventory.VendingMachineGUIMenu;
import net.mcreator.apocalypsenow.world.inventory.WashingmachineGUIMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.function.Supplier;

/**
 * 统一修复 Apocalypse Now 全部 27 个容器菜单的共性缺陷：
 * 1. MCR-61：修正 moveItemStackTo 第 1 处 slot.mayPlace 误传槽内已有物品而非待移入物品的缺陷；
 * 2. MCR-13：加固 stillValid 校验，要求 bound 为真且方块实体/实体满足存活、同维度与 8 格距离限制；
 * 3. 结构战利品解包：在构造器末尾同步数据给客户端前，主动传入服务端玩家调用 unpackLootTable，修复结构容器空箱与幸运缺失；
 * 4. 内存泄漏防护：客户端关闭菜单时清空对应菜单静态 guistate 映射表。
 */
@Mixin({
        AlicepackGUIMenu.class,
        CardboardGUIMenu.class,
        CorpseclothguiMenu.class,
        CorpsesackGUIMenu.class,
        CrateGUIMenu.class,
        HiddenstashplanksGUIMenu.class,
        IceGUIMenu.class,
        IronlockerboxguiMenu.class,
        IronsafeboxGUIMenu.class,
        LargeshelvesGUIMenu.class,
        MagazineboxesGUIMenu.class,
        MarketfridgeGUIMenu.class,
        MarketshelvesGUIMenu.class,
        MechanicstoolchestguiMenu.class,
        MedicalcrateboxGUIMenu.class,
        MedicalcrateGUIMenu.class,
        MedicineboxesGUIMenu.class,
        MilitarycrateGUIMenu.class,
        MilitarystorageGUIMenu.class,
        PalletstorageguiMenu.class,
        SedexGUIMenu.class,
        SuplyshelvesboxGUIMenu.class,
        SuplyshelvesGUIMenu.class,
        TrashcanguiMenu.class,
        TrashGUIMenu.class,
        VendingMachineGUIMenu.class,
        WashingmachineGUIMenu.class
})
public abstract class ApocContainerMenusMixin {
    @Shadow(remap = false)
    @Final
    public static HashMap<String, Object> guistate;

    @Shadow(remap = false)
    @Final
    public Level world;

    @Shadow(remap = false)
    @Final
    public Player entity;

    @Shadow(remap = false)
    private ContainerLevelAccess access;

    @Shadow(remap = false)
    private boolean bound;

    @Shadow(remap = false)
    private Supplier<Boolean> boundItemMatcher;

    @Shadow(remap = false)
    private Entity boundEntity;

    @Shadow(remap = false)
    private BlockEntity boundBlockEntity;

    @Inject(
            method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/network/FriendlyByteBuf;)V",
            at = @At("TAIL"),
            remap = false
    )
    private void apocbugfix$unpackLootTableOnConstruct(int id, Inventory inv, FriendlyByteBuf extraData, CallbackInfo ci) {
        ApocCoreHelper.unpackContainerLootForPlayer(this.boundBlockEntity, this.entity);
    }

    @Inject(
            method = "stillValid(Lnet/minecraft/world/entity/player/Player;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void apocbugfix$validateContainerAccess(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!ApocalypseNowBugFixConfig.isContainerAndBlockEntityFixesEnabled()) {
            return;
        }
        cir.setReturnValue(ApocCoreHelper.isMenuStillValid(
                player,
                this.bound,
                this.boundItemMatcher,
                this.boundBlockEntity,
                this.boundEntity,
                this.access
        ));
    }

    @Redirect(
            method = "moveItemStackTo(Lnet/minecraft/world/item/ItemStack;IIZ)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/inventory/Slot;mayPlace(Lnet/minecraft/world/item/ItemStack;)Z",
                    ordinal = 0
            )
    )
    private boolean apocbugfix$fixMoveItemStackToMayPlace(
            Slot slot,
            ItemStack existingStack,
            ItemStack incomingStack,
            int startIndex,
            int endIndex,
            boolean reverseDirection
    ) {
        if (!ApocalypseNowBugFixConfig.isContainerAndBlockEntityFixesEnabled()) {
            return slot.mayPlace(existingStack);
        }
        return !existingStack.isEmpty() && slot.mayPlace(incomingStack);
    }

    @Inject(
            method = "removed(Lnet/minecraft/world/entity/player/Player;)V",
            at = @At("TAIL")
    )
    private void apocbugfix$clearClientGuiStateOnRemoved(Player playerIn, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isContainerAndBlockEntityFixesEnabled()
                && this.world != null
                && this.world.isClientSide()
                && guistate != null
                && !guistate.isEmpty()) {
            guistate.clear();
        }
    }
}
