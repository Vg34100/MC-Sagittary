package net.vg.sagittary.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.vg.sagittary.compat.trinkets.TrinketsCompat;
import net.vg.sagittary.config.SagittarySettings;
import net.vg.sagittary.item.QuiverItem;
import net.vg.sagittary.util.ModIds;
//? if >=26.1 {
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
//? } else {
/*import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
*///? }

/**
 * A worn quiver slung across the player's back, a few boxes like the elytra or cape layer: the quiver,
 * its strap, and up to three fletchings showing above the rim (none when empty, three when full).
 */
//? if >=26.1 {
public final class QuiverBackLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public QuiverBackLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
//? } else {
/*public final class QuiverBackLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public QuiverBackLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
*///? }
        super(parent);
        ModelPart root = mesh().bakeRoot();
        quiver = root.getChild("quiver");
        strap = root.getChild("strap");
        fletchings = new ModelPart[]{quiver.getChild("arrow0"), quiver.getChild("arrow1"), quiver.getChild("arrow2")};
    }

    private static final net.minecraft.resources.Identifier TEXTURE = ModIds.of("textures/entity/quiver_back.png");
    private final ModelPart quiver;
    private final ModelPart strap;
    private final ModelPart[] fletchings;

    private static LayerDefinition mesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // Body space: the back is z = +2, the neck y = 0. Slung from the right shoulder to the left hip.
        PartDefinition quiver = root.addOrReplaceChild("quiver", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.0F, 0.0F, 3, 11, 3),
                PartPose.offsetAndRotation(1.0F, 1.5F, 2.0F, 0.0F, 0.0F, 0.45F));
        for (int i = 0; i < 3; i++) {
            quiver.addOrReplaceChild("arrow" + i, CubeListBuilder.create().texOffs(16, 0).addBox(-0.5F, -3.0F, -0.5F, 1, 3, 1),
                    PartPose.offsetAndRotation(-0.8F + i * 0.8F, -1.0F, 1.5F + (i == 1 ? 0.6F : -0.3F), 0.0F, 0.0F, (i - 1) * 0.12F));
        }
        root.addOrReplaceChild("strap", CubeListBuilder.create().texOffs(0, 16).addBox(-0.5F, 0.0F, -0.5F, 1, 14, 1),
                PartPose.offsetAndRotation(3.2F, 0.0F, -2.3F, 0.0F, 0.0F, 0.62F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    /** How many fletchings show for this player, or -1 when no quiver is worn. */
    public static int arrowsShowing(Player player) {
        if (!SagittarySettings.get(SagittarySettings.QUIVER_ON_BACK)) return -1;
        ItemStack quiver = TrinketsCompat.getEquippedBackQuiver(player);
        if (quiver.isEmpty()) {
            // Other players' hotbars are not sent to clients: they show a quiver from the back slot
            // or held in a hand; the local player also shows one carried in the hotbar.
            for (ItemStack held : new ItemStack[]{player.getOffhandItem(), player.getMainHandItem()})
                if (held.getItem() instanceof QuiverItem) { quiver = held; break; }
            if (quiver.isEmpty() && player == net.minecraft.client.Minecraft.getInstance().player) {
                for (int slot = 0; slot < 9; slot++) {
                    ItemStack stack = player.getInventory().getItem(slot);
                    if (stack.getItem() instanceof QuiverItem) { quiver = stack; break; }
                }
            }
        }
        if (quiver.isEmpty()) return -1;
        int count = 0;
        for (ItemStack arrows : QuiverItem.getArrowStacks(quiver)) count += arrows.getCount();
        int capacity = Math.max(1, QuiverItem.getCapacity(quiver));
        return count == 0 ? 0 : Math.min(3, 1 + count * 3 / (capacity + 1));
    }

    private void pose(int arrows) {
        for (int i = 0; i < fletchings.length; i++) fletchings[i].visible = arrows > (i == 1 ? 0 : i == 0 ? 1 : 2);
    }

    //? if >=26.1 {
    @Override
    public void submit(PoseStack poses, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
        int arrows = ((QuiverBackState) state).sagittary$quiverArrows();
        if (arrows < 0 || state.isInvisible || state.isSpectator) return;
        pose(arrows);
        getParentModel().setupAnim(state);
        poses.pushPose();
        getParentModel().root().translateAndRotate(poses);
        getParentModel().body.translateAndRotate(poses);
        collector.submitModelPart(quiver, poses, RenderTypes.entityCutout(TEXTURE), light, OverlayTexture.NO_OVERLAY, null);
        collector.submitModelPart(strap, poses, RenderTypes.entityCutout(TEXTURE), light, OverlayTexture.NO_OVERLAY, null);
        poses.popPose();
    }
    //? } else {
    /*@Override
    public void render(PoseStack poses, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float limbSwing, float limbAmount, float partialTick, float age, float yaw, float pitch) {
        if (player.isInvisible() || player.isSpectator()) return;
        int arrows = arrowsShowing(player);
        if (arrows < 0) return;
        pose(arrows);
        poses.pushPose();
        getParentModel().body.translateAndRotate(poses);
        var vertices = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        quiver.render(poses, vertices, light, OverlayTexture.NO_OVERLAY);
        strap.render(poses, vertices, light, OverlayTexture.NO_OVERLAY);
        poses.popPose();
    }
    *///? }
}
