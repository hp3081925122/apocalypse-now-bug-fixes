package com.hp.apocalypsenowbugfix.mixin.client;

import com.hp.apocalypsenowbugfix.client.ApocClientHelper;
import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.client.gui.AlicepackGUIScreen;
import net.mcreator.apocalypsenow.world.inventory.AlicepackGUIMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 复用静态缓存纹理绘制背包界面背景，消除 renderBg 每帧新建 ResourceLocation（MCR-39）。
 */
@Mixin(AlicepackGUIScreen.class)
public abstract class AlicepackGUIScreenMixin extends AbstractContainerScreen<AlicepackGUIMenu> {
    @Shadow(remap = false)
    @Final
    private static ResourceLocation texture;

    protected AlicepackGUIScreenMixin(AlicepackGUIMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "renderBg", at = @At("HEAD"), cancellable = true)
    private void apocfix$renderBgCached(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
        if (!ApocalypseNowBugFixConfig.isClientRenderCacheEnabled()) {
            return;
        }
        ApocClientHelper.renderAlicepackBg(guiGraphics, texture, this.leftPos, this.topPos, this.imageWidth, this.imageHeight);
        ci.cancel();
    }
}
