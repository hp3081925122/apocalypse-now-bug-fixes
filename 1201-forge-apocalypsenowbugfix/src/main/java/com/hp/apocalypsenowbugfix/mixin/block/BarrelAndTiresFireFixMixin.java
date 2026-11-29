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
import net.mcreator.apocalypsenow.block.PileoftiresBlock;
import net.mcreator.apocalypsenow.block.PinkpetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.PurplepetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.RedpetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.WhitepetrolbarrelBlock;
import net.mcreator.apocalypsenow.block.YellowpetrolbarrelBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 为 17 种油桶与轮胎堆启用原生顶部助燃火源（isFireSource），零刻开销实现顶面火焰永久燃烧（MCR-10），
 * 同时恢复原本无调度入口而失效的轮胎堆长燃玩法。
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
        PileoftiresBlock.class,
        PinkpetrolbarrelBlock.class,
        PurplepetrolbarrelBlock.class,
        RedpetrolbarrelBlock.class,
        WhitepetrolbarrelBlock.class,
        YellowpetrolbarrelBlock.class
})
public abstract class BarrelAndTiresFireFixMixin extends Block {
    protected BarrelAndTiresFireFixMixin(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFireSource(BlockState state, LevelReader level, BlockPos pos, Direction side) {
        if (ApocalypseNowBugFixConfig.isBlockAndMapFixesEnabled()
                && side == Direction.UP
                && state.getFluidState().isEmpty()) {
            return true;
        }
        return state.is(level.dimensionType().infiniburn());
    }
}
