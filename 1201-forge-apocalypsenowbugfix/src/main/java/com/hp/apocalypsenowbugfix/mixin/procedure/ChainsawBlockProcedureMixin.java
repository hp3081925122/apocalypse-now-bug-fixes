package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.procedures.ChainsawRightclickedOnBlockProcedure;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复电锯右键方块误写 mod:chainsaw、丢失方块实体 NBT 及双端重复扣耐久的问题（MCR-12/23/35）。
 */
@Mixin(ChainsawRightclickedOnBlockProcedure.class)
public abstract class ChainsawBlockProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$intercept(LevelAccessor world, double x, double y, double z, ItemStack itemstack, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isItemAndProcedureFixesEnabled()) {
            ApocItemAndProcHelper.handleChainsawBlock(world, x, y, z, itemstack);
            ci.cancel();
        }
    }
}
