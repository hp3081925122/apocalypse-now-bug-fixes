package com.hp.apocalypsenowbugfix.mixin.core;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import com.hp.apocalypsenowbugfix.helper.ApocCoreHelper;
import net.mcreator.apocalypsenow.ApocalypsenowMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.simple.SimpleChannel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 修复 ApocalypsenowMod#addNetworkMessage 在并行初始化阶段并发读写 messageID 与网络通道的问题（MCR-02）。
 */
@Mixin(value = ApocalypsenowMod.class, remap = false)
public abstract class ApocalypsenowModNetworkConcurrencyMixin {
    @Shadow(remap = false)
    @Final
    public static SimpleChannel PACKET_HANDLER;

    @Shadow(remap = false)
    private static int messageID;

    @Inject(method = "addNetworkMessage", at = @At("HEAD"), cancellable = true, remap = false)
    private static <T> void apocbugfix$syncAddNetworkMessage(
            Class<T> messageType,
            BiConsumer<T, FriendlyByteBuf> encoder,
            Function<FriendlyByteBuf, T> decoder,
            BiConsumer<T, Supplier<NetworkEvent.Context>> messageConsumer,
            CallbackInfo ci
    ) {
        if (!ApocalypseNowBugFixConfig.isCoreAndServerFixesEnabled()) {
            return;
        }
        synchronized (ApocCoreHelper.NETWORK_REGISTER_LOCK) {
            PACKET_HANDLER.registerMessage(messageID, messageType, encoder, decoder, messageConsumer);
            messageID++;
        }
        ci.cancel();
    }
}
