package com.hp.apocalypsenowbugfix.mixin.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 暴露原版实体构建器的分类字段修改器，用于修正 Looter1 错设环境分类导致的刷新与和平模式异常。
 */
@Mixin(EntityType.Builder.class)
public interface EntityTypeBuilderAccessor {
    @Accessor("category")
    @Mutable
    void apocbugfix$setCategory(MobCategory category);
}
