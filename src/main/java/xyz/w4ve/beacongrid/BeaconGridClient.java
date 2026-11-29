package xyz.w4ve.beacongrid;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import xyz.w4ve.beacongrid.client.GridCommand;
import xyz.w4ve.beacongrid.client.GridHud;
import xyz.w4ve.beacongrid.client.Keys;
import xyz.w4ve.beacongrid.render.GridRenderer;

public final class BeaconGridClient implements ClientModInitializer {
	public static final String MOD_ID = "beacongrid";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		GridConfig.get();
		Keys.init();
		GridCommand.init();
		LevelRenderEvents.END_MAIN.register(GridRenderer::render);
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "hud"), GridHud::render);
	}
}
