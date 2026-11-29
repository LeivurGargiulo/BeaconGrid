package xyz.w4ve.beacongrid.client;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import xyz.w4ve.beacongrid.GridConfig;
import xyz.w4ve.beacongrid.model.Grid;

/**
 * {@code /beacongrid}, alias {@code /bg}. Settings that matter while planning each have a
 * command; the rest are in {@code config/beacongrid.json}.
 */
public final class GridCommand {
	private GridCommand() {
	}

	public static void init() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> {
			for (String name : new String[] { "beacongrid", "bg" }) {
				dispatcher.register(root(name));
			}
		});
	}

	private static LiteralArgumentBuilder<FabricClientCommandSource> root(String name) {
		LiteralArgumentBuilder<FabricClientCommandSource> root = ClientCommands.literal(name);

		root.executes(c -> status(c.getSource()));

		root.then(ClientCommands.literal("radius")
				.then(ClientCommands.argument("blocks", IntegerArgumentType.integer(1, Grid.MAX_RADIUS))
						.executes(c -> {
							GridConfig config = GridConfig.get();
							config.radius = IntegerArgumentType.getInteger(c, "blocks");
							config.save();
							return reply(c.getSource(), "Radius " + config.radius + ", beacons every "
									+ config.grid().spacing() + " blocks");
						})));

		root.then(ClientCommands.literal("anchor")
				.executes(c -> {
					var player = c.getSource().getPlayer();
					return setAnchor(c.getSource(), player.getBlockX(), player.getBlockZ());
				})
				.then(ClientCommands.argument("x", IntegerArgumentType.integer())
						.then(ClientCommands.argument("z", IntegerArgumentType.integer())
								.executes(c -> setAnchor(c.getSource(), IntegerArgumentType.getInteger(c, "x"),
										IntegerArgumentType.getInteger(c, "z"))))));

		// "Cover this area": the fewest beacons, grid centred on it.
		root.then(ClientCommands.literal("area")
				.then(ClientCommands.argument("x1", IntegerArgumentType.integer())
						.then(ClientCommands.argument("z1", IntegerArgumentType.integer())
								.then(ClientCommands.argument("x2", IntegerArgumentType.integer())
										.then(ClientCommands.argument("z2", IntegerArgumentType.integer())
												.executes(c -> area(c.getSource(),
														IntegerArgumentType.getInteger(c, "x1"),
														IntegerArgumentType.getInteger(c, "z1"),
														IntegerArgumentType.getInteger(c, "x2"),
														IntegerArgumentType.getInteger(c, "z2"))))))));

		root.then(ClientCommands.literal("y")
				.then(ClientCommands.literal("follow").executes(c -> {
					GridConfig config = GridConfig.get();
					config.followPlayerY = true;
					config.save();
					return reply(c.getSource(), "Grid follows your height");
				}))
				.then(ClientCommands.argument("level", IntegerArgumentType.integer(-2048, 2048))
						.executes(c -> {
							GridConfig config = GridConfig.get();
							config.followPlayerY = false;
							config.y = IntegerArgumentType.getInteger(c, "level");
							config.save();
							return reply(c.getSource(), "Grid fixed at y=" + config.y);
						})));

		root.then(ClientCommands.literal("range")
				.then(ClientCommands.argument("cells", IntegerArgumentType.integer(0, 16)).executes(c -> {
					GridConfig config = GridConfig.get();
					config.rangeCells = IntegerArgumentType.getInteger(c, "cells");
					config.save();
					return reply(c.getSource(), "Drawing " + config.rangeCells + " cells around you");
				})));

		root.then(toggle("on", "BeaconGrid on", (config, v) -> config.enabled = true));
		root.then(toggle("off", "BeaconGrid off", (config, v) -> config.enabled = false));
		root.then(flag("lines", (config, v) -> config.showGridLines = v));
		root.then(flag("markers", (config, v) -> config.showBeaconMarkers = v));
		root.then(flag("cell", (config, v) -> config.showCurrentCell = v));
		root.then(flag("hud", (config, v) -> config.showHud = v));
		root.then(flag("seethrough", (config, v) -> config.seeThrough = v));
		return root;
	}

	private static LiteralArgumentBuilder<FabricClientCommandSource> toggle(String name, String message,
			BiConsumer<GridConfig, Boolean> change) {
		return ClientCommands.literal(name).executes(c -> {
			GridConfig config = GridConfig.get();
			change.accept(config, true);
			config.save();
			return reply(c.getSource(), message);
		});
	}

	private static LiteralArgumentBuilder<FabricClientCommandSource> flag(String name,
			BiConsumer<GridConfig, Boolean> change) {
		return ClientCommands.literal(name)
				.then(ClientCommands.argument("value", BoolArgumentType.bool()).executes(c -> {
					GridConfig config = GridConfig.get();
					boolean value = BoolArgumentType.getBool(c, "value");
					change.accept(config, value);
					config.save();
					return reply(c.getSource(), name + " " + (value ? "on" : "off"));
				}));
	}

	private static int setAnchor(FabricClientCommandSource source, int x, int z) {
		GridConfig config = GridConfig.get();
		config.anchorX = x;
		config.anchorZ = z;
		config.save();
		return reply(source, "A beacon goes at " + x + ", " + z);
	}

	private static int area(FabricClientCommandSource source, int x1, int z1, int x2, int z2) {
		GridConfig config = GridConfig.get();
		Grid.Plan plan = Grid.cover(config.radius, x1, z1, x2, z2);
		config.anchorX = plan.grid().anchorX();
		config.anchorZ = plan.grid().anchorZ();
		config.save();
		Grid grid = plan.grid();
		return reply(source, plan.beacons() + " beacons (" + plan.columns() + " x " + plan.rows()
				+ ") cover it. Grid centred on the area; first beacon at "
				+ grid.beaconX(grid.cellX(Math.min(x1, x2))) + ", " + grid.beaconZ(grid.cellZ(Math.min(z1, z2)))
				+ ", spare " + plan.spareX() + " x " + plan.spareZ() + " blocks");
	}

	private static int status(FabricClientCommandSource source) {
		GridConfig config = GridConfig.get();
		return reply(source, (config.enabled ? "on" : "off") + ", radius " + config.radius + ", spacing "
				+ config.grid().spacing() + ", beacon at " + config.anchorX + ", " + config.anchorZ
				+ ". /bg radius|anchor|area|y|range|lines|markers|cell|hud|seethrough|on|off");
	}

	private static int reply(FabricClientCommandSource source, String message) {
		source.sendFeedback(Component.literal("[BeaconGrid] ").withStyle(ChatFormatting.AQUA)
				.append(Component.literal(message).withStyle(ChatFormatting.WHITE)));
		return 1;
	}
}
