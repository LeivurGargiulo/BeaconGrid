package xyz.w4ve.beacongrid.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import xyz.w4ve.beacongrid.BeaconGridClient;
import xyz.w4ve.beacongrid.GridConfig;
import xyz.w4ve.beacongrid.Lang;

public final class Keys {
	private static final KeyMapping.Category CATEGORY =
			KeyMapping.Category.register(Identifier.fromNamespaceAndPath(BeaconGridClient.MOD_ID, "beacongrid"));

	private static final KeyMapping TOGGLE = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.beacongrid.toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_J, CATEGORY));
	private static final KeyMapping ANCHOR_HERE = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.beacongrid.anchor_here", InputConstants.Type.KEYBOARD,
					InputConstants.UNKNOWN.getValue(), CATEGORY));

	private static final KeyMapping SETTINGS = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.beacongrid.settings", InputConstants.Type.KEYBOARD, InputConstants.KEY_K, CATEGORY));

	private Keys() {
	}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(Keys::tick);
	}

	private static void tick(Minecraft mc) {
		GridConfig config = GridConfig.get();

		while (TOGGLE.consumeClick()) {
			config.enabled = !config.enabled;
			config.save();
			message(mc, Lang.t(config.enabled ? "msg_on" : "msg_off"));
		}

		while (SETTINGS.consumeClick()) {
			xyz.w4ve.beacongrid.client.gui.SettingsScreen.open();
		}

		while (ANCHOR_HERE.consumeClick()) {
			if (mc.player != null) {
				config.anchorX = mc.player.getBlockX();
				config.anchorZ = mc.player.getBlockZ();
				config.save();
				message(mc, Lang.t("msg_anchor", config.anchorX, config.anchorZ));
			}
		}
	}

	private static void message(Minecraft mc, String text) {
		if (mc.player != null) {
			mc.player.sendOverlayMessage(Component.literal(text));
		}
	}
}
