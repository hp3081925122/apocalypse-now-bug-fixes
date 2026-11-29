package com.hp.apocalypsenowbugfix.client;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import top.theillusivec4.curios.api.SlotContext;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 末日降临客户端渲染缓存与覆盖层辅助类（遵守 MCR-44，集中承载静态缓存与公共渲染逻辑）。
 */
public final class ApocClientHelper {
    // 三个 HUD 覆盖层与背包界面的静态纹理缓存，避免每帧重复构造 ResourceLocation
    public static final ResourceLocation CNV_OVERLAY_TEXTURE = new ResourceLocation("apocalypsenow", "textures/screens/cnv.png");
    public static final ResourceLocation NVE_OVERLAY_TEXTURE = new ResourceLocation("apocalypsenow", "textures/screens/nitghvisioneffect.png");
    public static final ResourceLocation SACK_OVERLAY_TEXTURE = new ResourceLocation("apocalypsenow", "textures/screens/sackoverlay.png");
    public static final ResourceLocation ALICEPACK_ICON_TEXTURE = new ResourceLocation("apocalypsenow", "textures/screens/alicepack.png");

    // 原模组 3D 盔甲类所在包前缀
    private static final String APOC_ITEM_PACKAGE_PREFIX = "net.mcreator.apocalypsenow.item.";

    // 按 IClientItemExtensions 单例与装备槽位缓存 3D 盔甲 HumanoidModel，资源重载时自动清空
    private static final ConcurrentHashMap<IClientItemExtensions, HumanoidModel<?>[]> ARMOR_MODEL_CACHE = new ConcurrentHashMap<>();

    // 按生物渲染器类缓存静态实体纹理路径，消除 93 个渲染器每帧堆分配
    private static final ConcurrentHashMap<Class<?>, ResourceLocation> MOB_TEXTURE_CACHE = new ConcurrentHashMap<>();

    private ApocClientHelper() {
    }

    /**
     * 判断是否为末日降临自带 3D 盔甲模型的客户端扩展对象。
     */
    public static boolean isApocArmorExtensions(ItemStack stack, IClientItemExtensions ext) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof ArmorItem)) {
            return false;
        }
        return ext != null
                && ext != IClientItemExtensions.DEFAULT
                && ext.getClass().getName().startsWith(APOC_ITEM_PACKAGE_PREFIX);
    }

    /**
     * 获取或首次烘焙并缓存末日降临 3D 盔甲模型，每帧仅同步潜行、骑乘、幼年状态并拷贝默认模型属性。
     */
    public static Model getOrBuildArmorModel(
            IClientItemExtensions ext,
            LivingEntity living,
            ItemStack stack,
            EquipmentSlot slot,
            HumanoidModel<?> defaultModel
    ) {
        if (living == null || slot == null || defaultModel == null) {
            return null;
        }
        HumanoidModel<?>[] slotModels = ARMOR_MODEL_CACHE.computeIfAbsent(
                ext,
                key -> new HumanoidModel<?>[EquipmentSlot.values().length]
        );
        int slotIndex = slot.ordinal();
        HumanoidModel<?> cached = slotModels[slotIndex];
        if (cached == null) {
            HumanoidModel<?> built = ext.getHumanoidArmorModel(living, stack, slot, defaultModel);
            if (built == null || built == defaultModel) {
                return defaultModel;
            }
            slotModels[slotIndex] = built;
            cached = built;
        }
        cached.crouching = living.isShiftKeyDown();
        cached.riding = defaultModel.riding;
        cached.young = living.isBaby();
        ForgeHooksClient.copyModelProperties(defaultModel, cached);
        return cached;
    }

    /**
     * 资源包或实体模型集重载时清空 3D 盔甲模型缓存，确保重新烘焙最新模型层。
     */
    public static void clearArmorModelCache() {
        ARMOR_MODEL_CACHE.clear();
    }

    /**
     * 仅在覆盖层满足显示条件时切换 OpenGL 状态并绘制，避免未佩戴装备时每帧空跑 GL 状态切换。
     */
    public static void renderHudOverlayIfActive(RenderGuiEvent.Pre event, boolean shouldDisplay, ResourceLocation texture) {
        if (!shouldDisplay || event == null || texture == null) {
            return;
        }
        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
        );
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        event.getGuiGraphics().blit(texture, 0, 0, 0.0F, 0.0F, width, height, width, height);
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /**
     * 使用静态缓存的纹理绘制背包界面背景与图标，消除每帧新建 ResourceLocation。
     */
    public static void renderAlicepackBg(
            GuiGraphics guiGraphics,
            ResourceLocation bgTexture,
            int leftPos,
            int topPos,
            int imageWidth,
            int imageHeight
    ) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        guiGraphics.blit(bgTexture, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, imageWidth, imageHeight);
        guiGraphics.blit(ALICEPACK_ICON_TEXTURE, leftPos + 64, topPos + 5, 0.0F, 0.0F, 16, 16, 16, 16);
        RenderSystem.disableBlend();
    }

    /**
     * 读取已缓存的生物渲染器纹理路径。
     */
    public static ResourceLocation getCachedMobTexture(Class<?> rendererClass) {
        if (rendererClass == null) {
            return null;
        }
        return MOB_TEXTURE_CACHE.get(rendererClass);
    }

    /**
     * 写入生物渲染器首次返回的静态纹理路径缓存。
     */
    public static void cacheMobTexture(Class<?> rendererClass, ResourceLocation location) {
        if (rendererClass != null && location != null) {
            MOB_TEXTURE_CACHE.putIfAbsent(rendererClass, location);
        }
    }

    /**
     * 判断 Curios 饰品佩戴者是否处于隐身状态，隐身时跳过饰品渲染避免浮空显示。
     */
    public static boolean shouldSkipCurioRender(SlotContext slotContext) {
        if (!ApocalypseNowBugFixConfig.isClientRenderCacheEnabled() || slotContext == null) {
            return false;
        }
        LivingEntity entity = slotContext.entity();
        return entity != null && entity.isInvisible();
    }
}
