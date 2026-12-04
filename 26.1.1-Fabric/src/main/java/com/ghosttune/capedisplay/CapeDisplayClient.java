package com.ghosttune.capedisplay;

import com.ghosttune.capedisplay.config.CapeConfig;
import com.ghosttune.capedisplay.texture.CapeTextureManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.TransferState;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

/**
 * 客户端事件挂钩：定期扫玩家、断线清缓存、可选的自动连接/第三人称/截图/退出自检。
 */
@Environment(EnvType.CLIENT)
public final class CapeDisplayClient {
    private static final int INTERVAL_TICKS = 20;
    private static int tickCounter;
    private static int worldTicks;
    private static boolean shotTaken;
    private static int connectCooldown;
    private static int stopDelay = -1;

    private CapeDisplayClient() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(CapeDisplayClient::onTick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            CapeTextureManager.INSTANCE.onDisconnect();
            CapeDisplayMod.dbg("已断开连接，清空在线玩家缓存");
            worldTicks = 0;
            shotTaken = false;
            connectCooldown = 0;
        });
    }

    private static void autoConnect() {
        String addr = CapeConfig.get().debugAutoConnect;
        if (addr == null || addr.isBlank()) {
            return;
        }
        addr = addr.trim();
        CapeDisplayMod.dbg("自动连接 {}", addr);
        Minecraft client = Minecraft.getInstance();
        ConnectScreen.startConnecting(new TitleScreen(), client,
                ServerAddress.parseString(addr),
                new ServerData("capedev", addr, ServerData.Type.OTHER),
                false,
                new TransferState(java.util.Map.of(), java.util.Map.of(), false));
    }

    private static void onTick(Minecraft client) {
        // 自检用：没进世界就按冷却反复尝试连本地测试服；进了世界自然停止。
        if (client.level == null) {
            if (--connectCooldown <= 0) {
                connectCooldown = 200;
                autoConnect();
            }
        } else {
            connectCooldown = 0;
        }

        if (stopDelay > 0 && --stopDelay == 0) {
            CapeDisplayMod.dbg("自检完成，关闭客户端");
            client.stop();
        }

        if (++tickCounter < INTERVAL_TICKS) {
            return;
        }
        tickCounter = 0;

        CapeConfig config = CapeConfig.get();
        if (!config.enabled) {
            return;
        }
        CapeTextureManager.INSTANCE.tick(client);

        if (client.level == null) {
            return;
        }
        worldTicks += INTERVAL_TICKS;

        // 自检用：第一人称根本看不见背后的披风，开这个开关会自动切第三人称背面。
        if (config.debugThirdPerson && client.player != null
                && client.options.getCameraType() == CameraType.FIRST_PERSON) {
            client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }

        // 自检用：进世界约 6 秒后截一张图（无人值守验收，探针不可用时靠它取画面）。
        if (config.debugScreenshot && !shotTaken && worldTicks >= 120) {
            shotTaken = true;
            // 这个重载的第一个参数是「游戏目录」，内部会再拼 screenshots/<时间戳>.png。
            Screenshot.grab(client.gameDirectory, client.getMainRenderTarget(), component -> { });
            CapeDisplayMod.dbg("已自动截图到 screenshots/");
            if (config.debugAutoQuit) {
                stopDelay = 40;
            }
        }
    }
}