package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.block.BlackpetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.BluepetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.BrownpetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.CyanpetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.GraypetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.GreenpetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.LightbluepetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.LigthgraypetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.LimepetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.MagentapetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.OrangepetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.PetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.PinkpetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.PurplepetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.RedpetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.WhitepetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.YellowpetrolbarrelBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 取消 17 种油桶的每 10 刻永久空转自调度（MCR-10），并将硬编码容量提示转为可翻译键（MCR-43）。
 */
@Mixin({
        BlackpetrolbarrelBlock.class,
        BluepetrolbarrelBlock.class,
        BrownpetrolbarrelBlock.class,
        CyanpetrolbarrelBlock.class,
        GraypetrolbarrelBlock.class,
        GreenpetrolbarrelBlock.class,
        LightbluepetrolbarrelBlock.class,
        LigthgraypetrolbarrelBlock.class,
        LimepetrolbarrelBlock.class,
        MagentapetrolbarrelBlock.class,
        OrangepetrolbarrelBlock.class,
        PetrolbarrelBlock.class,
        PinkpetrolbarrelBlock.class,
        PurplepetrolbarrelBlock.class,
        RedpetrolbarrelBlock.class,
        WhitepetrolbarrelBlock.class,
        YellowpetrolbarrelBlock.class
})
public abstract class BarrelOnPlaceAndTooltipMixin {
    @Redirect(
            method = "onPlace",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V"
            )
    )
    private void apocbf$cancelBarrelOnPlaceSchedule(Level world, BlockPos pos, Block block, int delay) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            world.scheduleTick(pos, block, delay);
        }
    }

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V"
            )
    )
    private void apocbf$cancelBarrelTickReschedule(ServerLevel world, BlockPos pos, Block block, int delay) {
        if (!ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            world.scheduleTick(pos, block, delay);
        }
    }

    @Redirect(
            method = "appendHoverText",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"
            )
    )
    private MutableComponent apocbf$translateBarrelCapacity(String text) {
        if (ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled() && ApocalypseNowBugFixConfig.isClientLocalizationEnabled()) {
            return Component.translatable("tooltip.apocalypsenow.barrel_capacity")
                    .withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC);
        }
        return Component.literal(text);
    }
}
