package com.hp.apocalypsenowbugfix.mixin.core;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocCoreHelper;
import net.mcreator.apocalypsenow.block.entity.BlackpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.BluepetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.BrownpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.CyanpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.GraypetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.GreenpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.LightbluepetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.LigthgraypetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.LimepetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.MagentapetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.OrangepetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.PetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.PinkpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.PurplepetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.RedpetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.WhitepetrolbarrelBlockEntity;
import net.mcreator.apocalypsenow.block.entity.YellowpetrolbarrelBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

/**
 * 缓存全部 17 个油桶方块实体的 FLUID_HANDLER 能力包装，并在 setRemoved / invalidateCaps 时安全失效释放（MCR-11），
 * 消除每次 getCapability 重复创建 LazyOptional 的堆分配与失效泄漏。
 */
@Mixin({
        BlackpetrolbarrelBlockEntity.class,
        BluepetrolbarrelBlockEntity.class,
        BrownpetrolbarrelBlockEntity.class,
        CyanpetrolbarrelBlockEntity.class,
        GraypetrolbarrelBlockEntity.class,
        GreenpetrolbarrelBlockEntity.class,
        LightbluepetrolbarrelBlockEntity.class,
        LigthgraypetrolbarrelBlockEntity.class,
        LimepetrolbarrelBlockEntity.class,
        MagentapetrolbarrelBlockEntity.class,
        OrangepetrolbarrelBlockEntity.class,
        PetrolbarrelBlockEntity.class,
        PinkpetrolbarrelBlockEntity.class,
        PurplepetrolbarrelBlockEntity.class,
        RedpetrolbarrelBlockEntity.class,
        WhitepetrolbarrelBlockEntity.class,
        YellowpetrolbarrelBlockEntity.class
})
public abstract class ApocPetrolBarrelFluidMixin implements ApocCoreHelper.ManagedFluidCapHolder {
    @Shadow(remap = false)
    @Final
    private FluidTank fluidTank;

    @Unique
    private LazyOptional<IFluidHandler> apocbugfix$fluidCap = LazyOptional.empty();

    @Inject(
            method = "getCapability(Lnet/minecraftforge/common/capabilities/Capability;Lnet/minecraft/core/Direction;)Lnet/minecraftforge/common/util/LazyOptional;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private <T> void apocbugfix$getCachedFluidHandler(
            Capability<T> capability,
            @Nullable Direction facing,
            CallbackInfoReturnable<LazyOptional<T>> cir
    ) {
        if (!ApocalypseNowBugFixConfig.isContainerAndBlockEntityFixesEnabled()) {
            return;
        }
        if (capability != ForgeCapabilities.FLUID_HANDLER) {
            return;
        }
        BlockEntity self = (BlockEntity) (Object) this;
        if (self.isRemoved()) {
            cir.setReturnValue(LazyOptional.empty());
            return;
        }
        if (this.apocbugfix$fluidCap == null || !this.apocbugfix$fluidCap.isPresent()) {
            this.apocbugfix$fluidCap = ApocCoreHelper.wrapFluidHandler(this.fluidTank);
        }
        cir.setReturnValue(this.apocbugfix$fluidCap.cast());
    }

    @Override
    public void apocbugfix$invalidateFluidCap() {
        if (this.apocbugfix$fluidCap != null) {
            this.apocbugfix$fluidCap.invalidate();
            this.apocbugfix$fluidCap = LazyOptional.empty();
        }
    }
}
