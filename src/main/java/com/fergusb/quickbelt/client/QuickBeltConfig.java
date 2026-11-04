package com.fergusb.quickbelt.client;

import com.fergusb.quickbelt.QuickBelt;
import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.SerializedName;
import com.mojang.blaze3d.platform.InputConstants;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class QuickBeltConfig {
	public static final class Keybinds {
		@SerializedName("belt_slot_1")
		public String beltSlot1 = "key.keyboard.r";
		@SerializedName("belt_slot_2")
		public String beltSlot2 = "key.keyboard.v";

		String get(int slot) {
			return slot == 0 ? this.beltSlot1 : this.beltSlot2;
		}

		void set(int slot, String key) {
			if (slot == 0) {
				this.beltSlot1 = key;
			} else {
				this.beltSlot2 = key;
			}
		}
	}

	public static final class HipItems {
		public float sideOffset = 4.2F;
		public float height = 11.0F;
		public float depth = 0.0F;
		public float itemScale = 0.5F;
		public float blockScale = 0.3F;
	}

	public Keybinds keybinds = new Keybinds();
	public HipItems hipItems = new HipItems();

	private static final Gson GSON = new GsonBuilder()
			.setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
			.setPrettyPrinting()
			.create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve(QuickBelt.MOD_ID + ".json");
	private static final int RELOAD_CHECK_INTERVAL = 20; // ticks

	private static QuickBeltConfig instance = new QuickBeltConfig();
	private static long lastModified = -1;
	private static int reloadTimer;
	private static boolean started;

	public static QuickBeltConfig get() {
		return instance;
	}

	public static void load() {
		if (!Files.exists(PATH)) {
			return;
		}
		try (Reader reader = Files.newBufferedReader(PATH)) {
			QuickBeltConfig loaded = GSON.fromJson(reader, QuickBeltConfig.class);
			if (loaded != null) {
				if (loaded.keybinds == null) {
					loaded.keybinds = new Keybinds();
				}
				if (loaded.hipItems == null) {
					loaded.hipItems = new HipItems();
				}
				instance = loaded;
			}
		} catch (IOException | JsonParseException e) {
			QuickBelt.LOGGER.error("Could not read {}: {}", PATH, e.getMessage());
		}
		lastModified = modifiedTime();
	}

	public static void save() {
		try {
			Files.createDirectories(PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(PATH)) {
				GSON.toJson(instance, writer);
			}
		} catch (IOException e) {
			QuickBelt.LOGGER.error("Could not write {}: {}", PATH, e.getMessage());
		}
		lastModified = modifiedTime();
	}

	public static void onClientStarted(Minecraft minecraft) {
		started = true;
		if (Files.exists(PATH)) {
			applyKeybinds(minecraft);
		} else {
			syncKeybindsFromGame();
			save();
		}
	}

	// Live update from config
	public static void tick(Minecraft minecraft) {
		if (!started || ++reloadTimer < RELOAD_CHECK_INTERVAL) {
			return;
		}
		reloadTimer = 0;
		if (modifiedTime() != lastModified) {
			load();
			applyKeybinds(minecraft);
			QuickBelt.LOGGER.info("Reloaded {}", PATH);
		}
	}

	// Update config from game options
	public static void onOptionsSaved() {
		if (started && syncKeybindsFromGame()) {
			save();
		}
	}

	private static void applyKeybinds(Minecraft minecraft) {
		boolean changed = false;
		for (int i = 0; i < QuickBeltClient.KEYS.length; i++) {
			KeyMapping mapping = QuickBeltClient.KEYS[i];
			String name = instance.keybinds.get(i);
			if (name == null || name.equals(mapping.saveString())) {
				continue;
			}
			InputConstants.Key key;
			try {
				key = InputConstants.getKey(name);
			} catch (RuntimeException e) {
				QuickBelt.LOGGER.error("Unknown key '{}' for belt slot {} in {}", name, i + 1, PATH);
				continue;
			}
			mapping.setKey(key);
			changed = true;
		}
		if (changed) {
			KeyMapping.resetMapping();
			minecraft.options.save();
		}
	}

	private static boolean syncKeybindsFromGame() {
		boolean changed = false;
		for (int i = 0; i < QuickBeltClient.KEYS.length; i++) {
			KeyMapping mapping = QuickBeltClient.KEYS[i];
			if (mapping == null) {
				continue;
			}
			String current = mapping.saveString();
			if (!current.equals(instance.keybinds.get(i))) {
				instance.keybinds.set(i, current);
				changed = true;
			}
		}
		return changed;
	}

	private static long modifiedTime() {
		try {
			return Files.exists(PATH) ? Files.getLastModifiedTime(PATH).toMillis() : -1;
		} catch (IOException e) {
			return -1;
		}
	}

	private QuickBeltConfig() {
	}
}
