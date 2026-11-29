package com.hp.apocalypsenowbugfix.mixin.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 访问原版方块属性内部字段的访问器接口，用于修复误设非遮挡与红石不传导的实心立方体方块（MCR-09）。
 */
@Mixin(BlockBehaviour.Properties.class)
public interface BlockBehaviourPropertiesAccessor {
    @Accessor("canOcclude")
    void apocbf$setCanOcclude(boolean canOcclude);

    @Accessor("isRedstoneConductor")
    void apocbf$setIsRedstoneConductor(BlockBehaviour.StatePredicate predicate);

    @Accessor("isSuffocating")
    void apocbf$setIsSuffocating(BlockBehaviour.StatePredicate predicate);

    @Accessor("isViewBlocking")
    void apocbf$setIsViewBlocking(BlockBehaviour.StatePredicate predicate);
}
