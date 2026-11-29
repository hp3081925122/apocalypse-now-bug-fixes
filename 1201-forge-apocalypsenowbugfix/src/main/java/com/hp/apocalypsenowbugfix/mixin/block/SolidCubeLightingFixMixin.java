package com.hp.apocalypsenowbugfix.mixin.block;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.block.AcaciacrateBlock;
import net.mcreator.apocalypsenow.block.BirchcrateBlock;
import net.mcreator.apocalypsenow.block.BlackConcreteBricksBlock;
import net.mcreator.apocalypsenow.block.BlackpetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.BlueConcreteBricksBlock;
import net.mcreator.apocalypsenow.block.BluepetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.BrownConcreteBricksBlock;
import net.mcreator.apocalypsenow.block.BrownpetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.CherrycrateBlock;
import net.mcreator.apocalypsenow.block.ConcretbricksBlock;
import net.mcreator.apocalypsenow.block.CyanconcretebricksBlock;
import net.mcreator.apocalypsenow.block.CyanpetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.DarkcrateBlock;
import net.mcreator.apocalypsenow.block.ExplosiveBarrelBlock;
import net.mcreator.apocalypsenow.block.GraypetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.GreenConcretebricksBlock;
import net.mcreator.apocalypsenow.block.GreenpetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.IroncrateBlock;
import net.mcreator.apocalypsenow.block.JunglecrateBlock;
import net.mcreator.apocalypsenow.block.LightBlueconcretebricksBlock;
import net.mcreator.apocalypsenow.block.LightGrayConcreteBricksBlock;
import net.mcreator.apocalypsenow.block.LightbluepetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.LigthgraypetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.LimeConcreteBricksBlock;
import net.mcreator.apocalypsenow.block.LimepetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.LogwithstoneBlock;
import net.mcreator.apocalypsenow.block.MagentaconcretebricksBlock;
import net.mcreator.apocalypsenow.block.MagentapetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.MangrovecrateBlock;
import net.mcreator.apocalypsenow.block.OrangeConcreteBricksBlock;
import net.mcreator.apocalypsenow.block.OrangepetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.PetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.PinkConcreteBricksBlock;
import net.mcreator.apocalypsenow.block.PinkpetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.PurpleConcreteBricksBlock;
import net.mcreator.apocalypsenow.block.PurplepetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.RainCollectorBlock;
import net.mcreator.apocalypsenow.block.RainCollectorFullBlock;
import net.mcreator.apocalypsenow.block.RedconcretebricksBlock;
import net.mcreator.apocalypsenow.block.RedpetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.SprucecrateBlock;
import net.mcreator.apocalypsenow.block.ToxicwastebarrelBlock;
import net.mcreator.apocalypsenow.block.WhiteConcreteBricksBlock;
import net.mcreator.apocalypsenow.block.WhitepetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.WoodencrateBlock;
import net.mcreator.apocalypsenow.block.YellowConcreteBricksBlock;
import net.mcreator.apocalypsenow.block.YellowpetrolbarrelBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复全部 47 个完全不透明实心立方体方块的错误透光问题（MCR-09）：
 * 恢复最大光照衰减（15）并关闭天光穿透。
 */
@Mixin({
        AcaciacrateBlock.class,
        BirchcrateBlock.class,
        BlackConcreteBricksBlock.class,
        BlackpetrolbarrelBlock.class,
        BlueConcreteBricksBlock.class,
        BluepetrolbarrelBlock.class,
        BrownConcreteBricksBlock.class,
        BrownpetrolbarrelBlock.class,
        CherrycrateBlock.class,
        ConcretbricksBlock.class,
        CyanconcretebricksBlock.class,
        CyanpetrolbarrelBlock.class,
        DarkcrateBlock.class,
        ExplosiveBarrelBlock.class,
        GraypetrolbarrelBlock.class,
        GreenConcretebricksBlock.class,
        GreenpetrolbarrelBlock.class,
        IroncrateBlock.class,
        JunglecrateBlock.class,
        LightBlueconcretebricksBlock.class,
        LightGrayConcreteBricksBlock.class,
        LightbluepetrolbarrelBlock.class,
        LigthgraypetrolbarrelBlock.class,
        LimeConcreteBricksBlock.class,
        LimepetrolbarrelBlock.class,
        LogwithstoneBlock.class,
        MagentaconcretebricksBlock.class,
        MagentapetrolbarrelBlock.class,
        MangrovecrateBlock.class,
        OrangeConcreteBricksBlock.class,
        OrangepetrolbarrelBlock.class,
        PetrolbarrelBlock.class,
        PinkConcreteBricksBlock.class,
        PinkpetrolbarrelBlock.class,
        PurpleConcreteBricksBlock.class,
        PurplepetrolbarrelBlock.class,
        RainCollectorBlock.class,
        RainCollectorFullBlock.class,
        RedconcretebricksBlock.class,
        RedpetrolbarrelBlock.class,
        SprucecrateBlock.class,
        ToxicwastebarrelBlock.class,
        WhiteConcreteBricksBlock.class,
        WhitepetrolbarrelBlock.class,
        WoodencrateBlock.class,
        YellowConcreteBricksBlock.class,
        YellowpetrolbarrelBlock.class
})
public abstract class SolidCubeLightingFixMixin {
    @Inject(method = "getLightBlock", at = @At("HEAD"), cancellable = true)
    private void apocbf$fixSolidLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            cir.setReturnValue(worldIn.getMaxLightLevel());
        }
    }

    @Inject(method = "propagatesSkylightDown", at = @At("HEAD"), cancellable = true)
    private void apocbf$fixSolidSkylight(BlockState state, BlockGetter reader, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()) {
            cir.setReturnValue(false);
        }
    }
}
