package com.hp.apocalypsenowbugfix.mixin.client;

import com.hp.apocalypsenowbugfix.client.ApocClientHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.mcreator.apocalypsenow.client.renderer.BalaclavaRenderer;
import net.mcreator.apocalypsenow.client.renderer.BandanaRenderer;
import net.mcreator.apocalypsenow.client.renderer.BandolierRenderer;
import net.mcreator.apocalypsenow.client.renderer.BlackbandanaRenderer;
import net.mcreator.apocalypsenow.client.renderer.BlackfacemaskRenderer;
import net.mcreator.apocalypsenow.client.renderer.BlackponchoRenderer;
import net.mcreator.apocalypsenow.client.renderer.BluebalaclavaRenderer;
import net.mcreator.apocalypsenow.client.renderer.BluebandanaRenderer;
import net.mcreator.apocalypsenow.client.renderer.BlueponchoRenderer;
import net.mcreator.apocalypsenow.client.renderer.BunnyearsRenderer;
import net.mcreator.apocalypsenow.client.renderer.DesertcamobalaclavaRenderer;
import net.mcreator.apocalypsenow.client.renderer.FacemaskRenderer;
import net.mcreator.apocalypsenow.client.renderer.ForestcamobalaclavaRenderer;
import net.mcreator.apocalypsenow.client.renderer.GlassesRenderer;
import net.mcreator.apocalypsenow.client.renderer.GreenbalaclavaRenderer;
import net.mcreator.apocalypsenow.client.renderer.GreenbandanaRenderer;
import net.mcreator.apocalypsenow.client.renderer.GreenponchoRenderer;
import net.mcreator.apocalypsenow.client.renderer.GrenadesbeltRenderer;
import net.mcreator.apocalypsenow.client.renderer.MilitarypilotheadsetRenderer;
import net.mcreator.apocalypsenow.client.renderer.Mo4gasmaskfaceadaptationRenderer;
import net.mcreator.apocalypsenow.client.renderer.Mo4gasmaskfaceadaptationforestcamoRenderer;
import net.mcreator.apocalypsenow.client.renderer.Mo4gasmaskfaceadaptationmudcamoRenderer;
import net.mcreator.apocalypsenow.client.renderer.Nv8160Renderer;
import net.mcreator.apocalypsenow.client.renderer.PilotheadsetbRenderer;
import net.mcreator.apocalypsenow.client.renderer.PinkbalaclavaRenderer;
import net.mcreator.apocalypsenow.client.renderer.PinkbandanaRenderer;
import net.mcreator.apocalypsenow.client.renderer.PinkponchoRenderer;
import net.mcreator.apocalypsenow.client.renderer.Ps31nvgRenderer;
import net.mcreator.apocalypsenow.client.renderer.RedbalaclavaRenderer;
import net.mcreator.apocalypsenow.client.renderer.RedbandanaRenderer;
import net.mcreator.apocalypsenow.client.renderer.RedponchoRenderer;
import net.mcreator.apocalypsenow.client.renderer.RedsunglassesRenderer;
import net.mcreator.apocalypsenow.client.renderer.SafetyheadphonesRenderer;
import net.mcreator.apocalypsenow.client.renderer.ShotgunbeltRenderer;
import net.mcreator.apocalypsenow.client.renderer.SkigogglesRenderer;
import net.mcreator.apocalypsenow.client.renderer.SnowcamobalaclavaRenderer;
import net.mcreator.apocalypsenow.client.renderer.StylizedglassesRenderer;
import net.mcreator.apocalypsenow.client.renderer.SunglassesRenderer;
import net.mcreator.apocalypsenow.client.renderer.UrbanbalaclavaRenderer;
import net.mcreator.apocalypsenow.client.renderer.WhitebalaclavaRenderer;
import net.mcreator.apocalypsenow.client.renderer.WhiteponchoRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.api.SlotContext;

/**
 * 为末日降临全部 41 个 Curios 饰品渲染器补齐隐身检查，防止隐身生物或玩家在空中浮空显示面罩与腰带。
 */
@Mixin(value = {
        BalaclavaRenderer.class,
        BandanaRenderer.class,
        BandolierRenderer.class,
        BlackbandanaRenderer.class,
        BlackfacemaskRenderer.class,
        BlackponchoRenderer.class,
        BluebalaclavaRenderer.class,
        BluebandanaRenderer.class,
        BlueponchoRenderer.class,
        BunnyearsRenderer.class,
        DesertcamobalaclavaRenderer.class,
        FacemaskRenderer.class,
        ForestcamobalaclavaRenderer.class,
        GlassesRenderer.class,
        GreenbalaclavaRenderer.class,
        GreenbandanaRenderer.class,
        GreenponchoRenderer.class,
        GrenadesbeltRenderer.class,
        MilitarypilotheadsetRenderer.class,
        Mo4gasmaskfaceadaptationforestcamoRenderer.class,
        Mo4gasmaskfaceadaptationmudcamoRenderer.class,
        Mo4gasmaskfaceadaptationRenderer.class,
        Nv8160Renderer.class,
        PilotheadsetbRenderer.class,
        PinkbalaclavaRenderer.class,
        PinkbandanaRenderer.class,
        PinkponchoRenderer.class,
        Ps31nvgRenderer.class,
        RedbalaclavaRenderer.class,
        RedbandanaRenderer.class,
        RedponchoRenderer.class,
        RedsunglassesRenderer.class,
        SafetyheadphonesRenderer.class,
        ShotgunbeltRenderer.class,
        SkigogglesRenderer.class,
        SnowcamobalaclavaRenderer.class,
        StylizedglassesRenderer.class,
        SunglassesRenderer.class,
        UrbanbalaclavaRenderer.class,
        WhitebalaclavaRenderer.class,
        WhiteponchoRenderer.class
}, remap = false)
public abstract class CurioRendererInvisibilityMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = false)
    private <T extends LivingEntity, M extends EntityModel<T>> void apocfix$skipWhenInvisible(
            ItemStack stack,
            SlotContext slotContext,
            PoseStack matrixStack,
            RenderLayerParent<T, M> renderLayerParent,
            MultiBufferSource renderTypeBuffer,
            int light,
            float limbSwing,
            float limbSwingAmount,
            float partialTicks,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            CallbackInfo ci
    ) {
        if (ApocClientHelper.shouldSkipCurioRender(slotContext)) {
            ci.cancel();
        }
    }
}
