package com.fergusb.quickbelt.client;

import com.fergusb.quickbelt.belt.BeltHolder;
import com.fergusb.quickbelt.belt.BeltUse;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class BeltHipLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	private static final RenderStateDataKey<ItemStackRenderState[]> ITEMS = RenderStateDataKey.create(() -> "quickbelt:belt_items");

	public BeltHipLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer) {
		super(renderer);
	}

	public static void extract(Avatar entity, AvatarRenderState state) {
		FabricRenderState data = (FabricRenderState) state;
		ItemStackRenderState[] items = data.getData(ITEMS);
		if (items == null) {
			items = new ItemStackRenderState[] {new ItemStackRenderState(), new ItemStackRenderState()};
			data.setData(ITEMS, items);
		}

		Minecraft minecraft = Minecraft.getInstance();
		for (int i = 0; i < items.length; i++) {
			ItemStack stack = ItemStack.EMPTY;
			if (entity instanceof Player player) {
				stack = player == minecraft.player
						? BeltUse.visibleStack(player, i)
						: ((BeltHolder) player).quickbelt$getVisibleBelt()[i];
			}
			if (stack.isEmpty()) {
				items[i].clear();
			} else {
				minecraft.getItemModelResolver().updateForLiving(items[i], stack, ItemDisplayContext.FIXED, entity);
			}
		}
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords,
			AvatarRenderState state, float yRot, float xRot) {
		ItemStackRenderState[] items = ((FabricRenderState) state).getData(ITEMS);
		if (items == null || state.isInvisible) {
			return;
		}

		QuickBeltConfig.HipItems hip = QuickBeltConfig.get().hipItems;
		for (int i = 0; i < items.length; i++) {
			if (items[i].isEmpty()) {
				continue;
			}
			float side = i == 0 ? 1.0F : -1.0F; // slot 1 = left, slot 2 = right
			poseStack.pushPose();
			this.getParentModel().body.translateAndRotate(poseStack);
			poseStack.translate(side * hip.sideOffset / 16.0F, hip.height / 16.0F, hip.depth / 16.0F);
			poseStack.rotateDegrees(Axis.YP, 90.0F);
			poseStack.rotateDegrees(Axis.ZP, 180.0F);
			float scale = items[i].usesBlockLight() ? hip.blockScale : hip.itemScale;
			poseStack.scale(scale, scale, scale);
			items[i].submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
			poseStack.popPose();
		}
	}
}
