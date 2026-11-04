package com.fergusb.quickbelt.mixin;

import com.fergusb.quickbelt.belt.BeltContainer;
import com.fergusb.quickbelt.belt.BeltHolder;
import com.fergusb.quickbelt.belt.BeltUse;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin implements BeltHolder {
	@Unique
	private final BeltContainer quickbelt$belt = new BeltContainer();
	@Unique
	private int quickbelt$activeSlot = -1;
	@Unique
	private int quickbelt$pendingTicks;
	@Unique
	private ItemStack quickbelt$usedItem = ItemStack.EMPTY;
	@Unique
	private ItemStack quickbelt$swappedOutOffhand = ItemStack.EMPTY;
	@Unique
	private final ItemStack[] quickbelt$visibleBelt = {ItemStack.EMPTY, ItemStack.EMPTY};

	@Override
	public BeltContainer quickbelt$getBelt() {
		return this.quickbelt$belt;
	}

	@Override
	public int quickbelt$getActiveSlot() {
		return this.quickbelt$activeSlot;
	}

	@Override
	public void quickbelt$setActiveSlot(int slot) {
		this.quickbelt$activeSlot = slot;
	}

	@Override
	public int quickbelt$getPendingTicks() {
		return this.quickbelt$pendingTicks;
	}

	@Override
	public void quickbelt$setPendingTicks(int ticks) {
		this.quickbelt$pendingTicks = ticks;
	}

	@Override
	public ItemStack quickbelt$getUsedItem() {
		return this.quickbelt$usedItem;
	}

	@Override
	public void quickbelt$setUsedItem(ItemStack stack) {
		this.quickbelt$usedItem = stack;
	}

	@Override
	public ItemStack quickbelt$getSwappedOutOffhand() {
		return this.quickbelt$swappedOutOffhand;
	}

	@Override
	public void quickbelt$setSwappedOutOffhand(ItemStack stack) {
		this.quickbelt$swappedOutOffhand = stack;
	}

	@Override
	public ItemStack[] quickbelt$getVisibleBelt() {
		return this.quickbelt$visibleBelt;
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void quickbelt$load(ValueInput input, CallbackInfo ci) {
		this.quickbelt$belt.load(input);
	}

	// If player is saved mid-use, save belt item in the belt and real offhand item in the offhand, then restore the in-use state
	@Inject(method = "addAdditionalSaveData", at = @At("HEAD"))
	private void quickbelt$beforeSave(ValueOutput output, CallbackInfo ci) {
		if (this.quickbelt$activeSlot >= 0) {
			BeltUse.exchange((Player) (Object) this, this.quickbelt$activeSlot);
		}
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void quickbelt$save(ValueOutput output, CallbackInfo ci) {
		this.quickbelt$belt.save(output);
		if (this.quickbelt$activeSlot >= 0) {
			BeltUse.exchange((Player) (Object) this, this.quickbelt$activeSlot);
		}
	}

	@Inject(method = "dropEquipment", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/player/Inventory;dropAll()V", shift = At.Shift.AFTER))
	private void quickbelt$dropBelt(ServerLevel level, CallbackInfo ci) {
		Player self = (Player) (Object) this;
		for (int i = 0; i < this.quickbelt$belt.getContainerSize(); i++) {
			ItemStack stack = this.quickbelt$belt.removeItemNoUpdate(i);
			if (stack.isEmpty() || EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
				continue;
			}
			ItemEntity drop = self.createItemStackToDrop(stack, true, false);
			if (drop != null) {
				level.addFreshEntity(drop);
			}
		}
	}
}
