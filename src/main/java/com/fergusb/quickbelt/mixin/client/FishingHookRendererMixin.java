package com.fergusb.quickbelt.mixin.client;

import com.fergusb.quickbelt.belt.BeltHolder;
import com.fergusb.quickbelt.client.QuickBeltConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FishingHookRenderer.class)
public abstract class FishingHookRendererMixin {
	@Unique
	private static final double PIXEL = 0.9375 / 16.0;

	@Inject(method = "getPlayerHandPos", at = @At("HEAD"), cancellable = true)
	private void quickbelt$lineFromBelt(Player owner, float swing, float partialTicks, CallbackInfoReturnable<Vec3> cir) {
		if (owner.getMainHandItem().is(Items.FISHING_ROD) || owner.getOffhandItem().is(Items.FISHING_ROD)) {
			return;
		}
		int slot = quickbelt$beltRodSlot(owner);
		if (slot < 0) {
			return;
		}
		float side = slot == 0 ? -1.0F : 1.0F; // slot 1 = player's left, slot 2 = player's right

		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.options.getCameraType().isFirstPerson() && owner == minecraft.player) {
			// First person
			Camera camera = minecraft.getEntityRenderDispatcher().camera;
			float fov = minecraft.options.fov().get().intValue();
			Vec3 viewVec = camera.getNearPlane(fov).getPointOnPlane(side * 0.5F, -1.2F).scale(960.0 / fov);
			cir.setReturnValue(owner.getEyePosition(partialTicks).add(viewVec));
			return;
		}

		// Third person
		QuickBeltConfig.HipItems hip = QuickBeltConfig.get().hipItems;
		double scale = owner.getScale() * PIXEL;
		float yRot = Mth.lerp(partialTicks, owner.yBodyRotO, owner.yBodyRot) * Mth.DEG_TO_RAD;
		double sin = Mth.sin(yRot);
		double cos = Mth.cos(yRot);
		double out = -side * hip.sideOffset * scale; // positive = left
		double back = hip.depth * scale; // positive = back
		double up = (24.0 - hip.height) * scale - (owner.isCrouching() ? 0.2 : 0.0);
		// left = (cos, 0, sin), forward = (-sin, 0, cos)
		Vec3 offset = new Vec3(cos * out + sin * back, up, sin * out - cos * back);
		cir.setReturnValue(owner.getPosition(partialTicks).add(offset));
	}

	// Which belt slot holds a fishing rod, or -1
	@Unique
	private static int quickbelt$beltRodSlot(Player owner) {
		BeltHolder holder = (BeltHolder) owner;
		boolean own = owner == Minecraft.getInstance().player;
		for (int i = 0; i < holder.quickbelt$getBelt().getContainerSize(); i++) {
			ItemStack stack = own ? holder.quickbelt$getBelt().getItem(i) : holder.quickbelt$getVisibleBelt()[i];
			if (stack.is(Items.FISHING_ROD)) {
				return i;
			}
		}
		return -1;
	}
}
