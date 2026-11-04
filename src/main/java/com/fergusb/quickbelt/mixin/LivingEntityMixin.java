package com.fergusb.quickbelt.mixin;

import com.fergusb.quickbelt.belt.BeltContainer;
import com.fergusb.quickbelt.belt.BeltHolder;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DeathProtection;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	// Lets a totem of undying save the player from a belt slot
	@Inject(method = "checkTotemDeathProtection", at = @At("HEAD"), cancellable = true)
	private void quickbelt$beltTotem(DamageSource killingDamage, CallbackInfoReturnable<Boolean> cir) {
		if (!((Object) this instanceof Player player) || killingDamage.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return;
		}
		for (InteractionHand hand : InteractionHand.values()) {
			if (player.getItemInHand(hand).has(DataComponents.DEATH_PROTECTION)) {
				return; // let vanilla use the one in hand
			}
		}

		BeltContainer belt = ((BeltHolder) player).quickbelt$getBelt();
		for (int i = 0; i < belt.getContainerSize(); i++) {
			ItemStack stack = belt.getItem(i);
			DeathProtection protection = stack.get(DataComponents.DEATH_PROTECTION);
			if (protection == null) {
				continue;
			}

			ItemStack protectionItem = stack.copy();
			stack.shrink(1);
			belt.setChanged();
			if (player instanceof ServerPlayer serverPlayer) {
				serverPlayer.awardStat(Stats.ITEM_USED.get(protectionItem.getItem()));
				CriteriaTriggers.USED_TOTEM.trigger(serverPlayer, protectionItem);
				protectionItem.causeUseVibration(player, GameEvent.ITEM_INTERACT_FINISH);
			}
			player.setHealth(1.0F);
			protection.applyEffects(protectionItem, player);
			player.level().broadcastEntityEvent(player, (byte) 35);
			cir.setReturnValue(true);
			return;
		}
	}
}
