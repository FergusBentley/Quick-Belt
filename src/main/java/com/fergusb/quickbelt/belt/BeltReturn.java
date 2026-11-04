package com.fergusb.quickbelt.belt;

import com.fergusb.quickbelt.QuickBelt;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;

// Makes thrown items that can be picked up again go back into the belt slot they were thrown from.
public final class BeltReturn {
	public record Tag(UUID owner, int slot) {
		public static final Codec<Tag> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				UUIDUtil.CODEC.fieldOf("owner").forGetter(Tag::owner),
				Codec.INT.fieldOf("slot").forGetter(Tag::slot)
		).apply(instance, Tag::new));
	}

	public static final AttachmentType<Tag> RETURN_TO_BELT =
			AttachmentRegistry.createPersistent(QuickBelt.id("return_to_belt"), Tag.CODEC);

	private BeltReturn() {
	}

	public static void init() {
	}

	public static void onProjectileSpawned(AbstractArrow projectile) {
		if (!(projectile.getOwner() instanceof Player player)) {
			return;
		}
		BeltHolder holder = BeltUse.holder(player);
		int slot = holder.quickbelt$getActiveSlot();
		ItemStack used = holder.quickbelt$getUsedItem();
		if (slot >= 0 && !used.isEmpty() && ItemStack.isSameItem(projectile.getPickupItemStackOrigin(), used)) {
			projectile.setAttached(RETURN_TO_BELT, new Tag(player.getUUID(), slot));
		}
	}

	public static boolean tryReturnToBelt(AbstractArrow projectile, Player player, ItemStack stack) {
		Tag tag = projectile.getAttached(RETURN_TO_BELT);
		if (tag == null || !tag.owner().equals(player.getUUID()) || stack.isEmpty()) {
			return false;
		}
		BeltHolder holder = BeltUse.holder(player);
		BeltContainer belt = holder.quickbelt$getBelt();
		int slot = tag.slot();
		if (slot < 0 || slot >= belt.getContainerSize() || slot == holder.quickbelt$getActiveSlot()) {
			return false;
		}

		ItemStack current = belt.getItem(slot);
		if (current.isEmpty()) {
			belt.setItem(slot, stack.copy());
		} else if (ItemStack.isSameItemSameComponents(current, stack)
				&& current.getCount() + stack.getCount() <= current.getMaxStackSize()) {
			current.grow(stack.getCount());
		} else {
			return false;
		}
		belt.setChanged();
		return true;
	}
}
