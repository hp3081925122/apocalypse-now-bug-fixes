package com.hp.apocalypsenowbugfix.mixin.procedure;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocItemAndProcHelper;
import net.mcreator.apocalypsenow.procedures.FurnitureWrenchRightclickedOnBlockProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复家具扳手切换 6 种金属货架时未先清空旧方块实体容器导致每次点击整箱翻倍刷物（DUPE）的严重漏洞。
 */
@Mixin(FurnitureWrenchRightclickedOnBlockProcedure.class)
public abstract class FurnitureWrenchProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void apocalypsenowbugfix$safeFurnitureSwap(LevelAccessor world, double x, double y, double z, Entity entity, CallbackInfo ci) {
        if (ApocalypseNowBugFixConfig.isItemAndProcedureFixesEnabled()) {
            ApocItemAndProcHelper.handleFurnitureWrench(world, x, y, z, entity);
            ci.cancel();
        }
    }
}
