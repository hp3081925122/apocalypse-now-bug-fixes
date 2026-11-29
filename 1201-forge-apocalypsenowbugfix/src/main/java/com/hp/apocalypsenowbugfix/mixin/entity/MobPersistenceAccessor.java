package com.hp.apocalypsenowbugfix.mixin.entity;

import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 暴露生物持久化标记字段修改器，用于清除自然刷新人类实体在构造器中硬编码的默认持久化。
 */
@Mixin(Mob.class)
public interface MobPersistenceAccessor {
    @Accessor("persistenceRequired")
    void apocbugfix$setPersistenceRequired(boolean persistenceRequired);
}
