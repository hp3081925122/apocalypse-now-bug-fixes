package com.hp.apocalypsenowbugfix.mixin.core;

import com.hp.apocalypsenowbugfix.config.ApocalypseNowBugFixConfig;
import net.mcreator.apocalypsenow.network.NigthvisionkeybindMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.simple.SimpleChannel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 修复夜视按键映射在客户端按下时的空指针崩溃与双端重复触发缺陷（MCR-03/MCR-05/MCR-35）：
 * 1. 标题界面、打开界面或未连接服务端时按 N 键不再发包，避免触发空指针；
 * 2. 拦截客户端本地直调 NigthvisionkeybindMessage#pressAction，仅由服务端权威执行，
 *    消除双重重叠音效以及客户端本地强删药水造成的状态竞态。
 * 注意：本类仅应注册到 mixins 配置的 client 数组中。
 */
@Mixin(targets = "net.mcreator.apocalypsenow.init.ApocalypsenowModKeyMappings$1")
public abstract class ApocalypsenowModKeyMappingsClientMixin {
    @Redirect(
            method = "setDown(Z)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/network/simple/SimpleChannel;sendToServer(Ljava/lang/Object;)V",
                    remap = false
            )
    )
    private void apocbugfix$guardSendToServer(SimpleChannel channel, Object message) {
        Minecraft minecraft = Minecraft.getInstance();
        if (ApocalypseNowBugFixConfig.isCoreAndServerFixesEnabled()) {
            if (minecraft.player == null
                    || minecraft.level == null
                    || minecraft.screen != null
                    || minecraft.getConnection() == null) {
                return;
            }
        } else if (minecraft.getConnection() == null) {
            return;
        }
        channel.sendToServer(message);
    }

    @Redirect(
            method = "setDown(Z)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/mcreator/apocalypsenow/network/NigthvisionkeybindMessage;pressAction(Lnet/minecraft/world/entity/player/Player;II)V",
                    remap = false
            )
    )
    private void apocbugfix$skipClientLocalPressAction(Player entity, int type, int pressedms) {
        if (ApocalypseNowBugFixConfig.isCoreAndServerFixesEnabled()) {
            return;
        }
        if (entity != null) {
            NigthvisionkeybindMessage.pressAction(entity, type, pressedms);
        }
    }
}
