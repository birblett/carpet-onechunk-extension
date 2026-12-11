package com.birblett.spearless;

import com.birblett.CarpetOneChunkSettings;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class SpearCheck {
	public static final TagKey<Item> SPEARS = TagKey.create(Registries.ITEM,
			Identifier.fromNamespaceAndPath("minecraft", "spears"));

	/**
	 * Non-null only while Mob#convertTo is running on this thread.
	 * Holds whether the ORIGINAL mob was already holding a spear before converting.
	 */
	public static final ThreadLocal<Boolean> CONVERSION_SOURCE_HAD_SPEAR = new ThreadLocal<>();

	private SpearCheck() {
	}

	public static boolean holdsSpear(Mob mob) {
		return mob.getMainHandItem().is(SPEARS) || mob.getOffhandItem().is(SPEARS);
	}

	/**
	 * Called once per entity, right before it is first added to a world.
	 * Removes spears the game randomly gave it at spawn. The mob itself always
	 * spawns.
	 */
	public static void stripRolledSpears(Entity entity) {
		if (!(entity instanceof Mob mob) || !holdsSpear(mob)) {
			return;
		}

		Boolean sourceHadSpear = CONVERSION_SOURCE_HAD_SPEAR.get();
		if (sourceHadSpear != null) {
			// Conversion (villager -> zombie villager, pig -> zombified piglin, zombie ->
			// drowned...).
			// Keep a spear carried over from the original mob (one it picked up);
			// remove one freshly rolled during the conversion.
			if (!sourceHadSpear) {
				stripSpears(mob);
			}
			return;
		}

		// Only mobs whose equipment was randomly rolled. Mobs given explicit equipment
		// (/summon with NBT, custom spawner data) keep their spears.
		if (((SpawnTracked) mob).spearless$wasFinalized()) {
			stripSpears(mob);
		}
	}

	private static void stripSpears(Mob mob) {
		for (EquipmentSlot slot : new EquipmentSlot[] { EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND }) {
			ItemStack is = switch (CarpetOneChunkSettings.spearSpawnOverride) {
				case "sword" -> Items.IRON_SWORD.getDefaultInstance();
				case "shovel" -> Items.IRON_SHOVEL.getDefaultInstance();
				default -> ItemStack.EMPTY;
			};
			if (mob.getItemBySlot(slot).is(SPEARS)) {
				mob.setItemSlot(slot, is);
			}
		}
	}
}
