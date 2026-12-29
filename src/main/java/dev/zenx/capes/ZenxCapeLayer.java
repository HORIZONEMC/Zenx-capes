package dev.zenx.capes;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerCapeModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Draws the locally selected ZENX or local-library cape on the user's avatar. */
public final class ZenxCapeLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private final PlayerCapeModel capeModel;

    public ZenxCapeLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityModelSet modelSet) {
        super(parent);
        this.capeModel = new PlayerCapeModel(modelSet.bakeLayer(ModelLayers.PLAYER_CAPE));
    }

    @Override
    public void submit(PoseStack poseStack,
                       SubmitNodeCollector collector,
                       int packedLight,
                       AvatarRenderState state,
                       float bodyYaw,
                       float headPitch) {
        CapeCatalog.Cape selected = ZenxCapes.selection() == null
            ? null : CapeCatalog.find(ZenxCapes.selection().selected());
        Minecraft client = Minecraft.getInstance();
        if (selected == null || state.isSpectator
            || client.player == null || state.id != client.player.getId()) return;

        capeModel.setupAnim(state);
        renderColoredCutoutModel(capeModel, ZenxCapeTexture.TEXTURE_ID, poseStack, collector,
            packedLight, state, 0xFFFFFFFF, OverlayTexture.NO_OVERLAY);
    }
}
