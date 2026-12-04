package com.ghosttune.capedisplay.mixin;

import com.ghosttune.capedisplay.texture.CapeTextureManager;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 把玩家的皮肤数据里的 cape 换成我们从披风站拿到的纹理。
 *
 * <p>不动渲染代码：原版 {@code CapeLayer} 读的是 {@code AvatarRenderState.skin.cape().texturePath()}，
 * 我们只要让 {@code getSkin()} 返回的 {@link PlayerSkin} 带上自定义 cape 纹理，
 * 披风模型、摆动动画、鞘翅时的收起逻辑全都沿用原版。</p>
 */
@Mixin(AbstractClientPlayer.class)
public abstract class PlayerSkinCapeMixin {

    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void capedisplay$overrideCape(CallbackInfoReturnable<PlayerSkin> cir) {
        PlayerSkin base = cir.getReturnValue();
        if (base == null) {
            return;
        }
        AbstractClientPlayer self = (AbstractClientPlayer) (Object) this;
        CapeTextureManager.CapeAsset cape = CapeTextureManager.INSTANCE.capeFor(self.getUUID());
        if (cape == null) {
            return;
        }
        cir.setReturnValue(new PlayerSkin(
                base.body(),
                new ClientAsset.ResourceTexture(cape.id(), cape.texture()),
                base.elytra(),
                base.model(),
                base.secure()));
    }
}