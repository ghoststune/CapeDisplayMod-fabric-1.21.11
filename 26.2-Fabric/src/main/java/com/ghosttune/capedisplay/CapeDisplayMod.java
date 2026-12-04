package com.ghosttune.capedisplay;

import com.ghosttune.capedisplay.command.CapeDisplayCommand;
import com.ghosttune.capedisplay.config.CapeConfig;
import com.ghosttune.capedisplay.texture.CapeTextureManager;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;

/**
 * 模组入口（仅客户端）。
 *
 * <p>披风显示分三层：</p>
 * <ul>
 *   <li>{@link CapeDataProvider} —— 按玩家名查披风直链（Mojang / LittleSkin / 自定义皮肤站 / 手动覆盖）；</li>
 *   <li>{@link CapeTextureManager} —— 下载、缓存、缩放并注册纹理；</li>
 *   <li>{@code com.ghosttune.capedisplay.mixin.PlayerSkinCapeMixin} —— 把原版 {@code getSkin()} 的 cape 换掉，
 *       渲染完全复用原版 {@code CapeLayer}。</li>
 * </ul>
 */
public class CapeDisplayMod implements ClientModInitializer {
    public static final String MOD_ID = "capedisplay";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        CapeConfig config = CapeConfig.get();
        CapeTextureManager.INSTANCE.init();
        CapeDisplayClient.register();
        CapeDisplayCommand.register();
        LOGGER.info("[capedisplay] 初始化完成：开关={} 来源={} littleskinRoot={}",
                config.enabled, config.sources, config.littleskinRoot);
    }

    /** 调试输出，受配置里的 {@code debug} 开关控制。 */
    public static void dbg(String format, Object... args) {
        if (CapeConfig.get().debug) {
            LOGGER.info(String.format(Locale.ROOT, format, args));
        }
    }
}