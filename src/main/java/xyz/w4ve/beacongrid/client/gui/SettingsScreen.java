package xyz.w4ve.beacongrid.client.gui;

import dev.leivur.ui.config.ConfigBuilder;
import dev.leivur.ui.feedback.Toasts;
import dev.leivur.ui.logic.SliderMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import xyz.w4ve.beacongrid.GridConfig;
import xyz.w4ve.beacongrid.Lang;
import xyz.w4ve.beacongrid.model.Grid;

/** The one settings screen (Mod Menu, or the key in game), built with LeivurUI's ConfigBuilder. */
public final class SettingsScreen {
	/** The two corners typed for "cover this area"; not saved, only used by the action. */
	private static final int[] AREA = new int[4];

	private SettingsScreen() {
	}

	public static void open() {
		Minecraft mc = Minecraft.getInstance();
		mc.setScreenAndShow(create(mc.gui.screen()));
	}

	public static Screen create(Screen parent) {
		GridConfig c = GridConfig.get();
		int big = Integer.MAX_VALUE / 2;
		return ConfigBuilder.create(Lang.t("title"))
				.onSave(c::save)
				.section(Lang.t("overlay"))
				.toggle(Lang.t("overlay"), () -> c.enabled, v -> c.enabled = v, true)
				.toggle(Lang.t("lines"), () -> c.showGridLines, v -> c.showGridLines = v, true)
				.toggle(Lang.t("markers"), () -> c.showBeaconMarkers, v -> c.showBeaconMarkers = v, true)
				.toggle(Lang.t("tint"), () -> c.showCurrentCell, v -> c.showCurrentCell = v, true)
				.toggle(Lang.t("info"), () -> c.showHud, v -> c.showHud = v, true)
				.toggle(Lang.t("see_through"), () -> c.seeThrough, v -> c.seeThrough = v, true)
				.integer(Lang.t("range").split(" / ")[0], () -> c.rangeCells, v -> c.rangeCells = v, 2, 0, 16)
				.integer(Lang.t("range").contains(" / ") ? Lang.t("range").split(" / ")[1] : Lang.t("range"),
						() -> c.maxDistance, v -> c.maxDistance = v, 256, 16, 4096)
				.integer(Lang.t("marker_height"), () -> c.markerHeight, v -> c.markerHeight = v, 16, 1, 1024)
				.section(Lang.t("position"))
				.slider(Lang.t("radius", c.grid().spacing()), SliderMapping.linear(1, Grid.MAX_RADIUS, 1),
						() -> c.radius, v -> c.radius = (int) v, 50, v -> Component.literal(Integer.toString((int) v)))
				.integer("X", () -> c.anchorX, v -> c.anchorX = v, 0, -big, big)
				.integer("Z", () -> c.anchorZ, v -> c.anchorZ = v, 0, -big, big)
				.action(Lang.t("at_feet"), () -> {
					Minecraft mc = Minecraft.getInstance();
					if (mc.player == null) return;
					c.anchorX = mc.player.getBlockX();
					c.anchorZ = mc.player.getBlockZ();
					mc.setScreenAndShow(create(parent));
				})
				.toggle(Lang.t("follow_y"), () -> c.followPlayerY, v -> c.followPlayerY = v, false)
				.integer(Lang.t("fixed_y"), () -> c.y, v -> c.y = v, 64, -2048, 2048)
				.section(Lang.t("area_corners"))
				.integer("x1", () -> AREA[0], v -> AREA[0] = v, 0, -big, big)
				.integer("z1", () -> AREA[1], v -> AREA[1] = v, 0, -big, big)
				.integer("x2", () -> AREA[2], v -> AREA[2] = v, 0, -big, big)
				.integer("z2", () -> AREA[3], v -> AREA[3] = v, 0, -big, big)
				.action(Lang.t("cover"), () -> {
					Grid.Plan plan = Grid.cover(c.radius, AREA[0], AREA[1], AREA[2], AREA[3]);
					c.anchorX = plan.grid().anchorX();
					c.anchorZ = plan.grid().anchorZ();
					Toasts.success(Component.literal(Lang.t("cover")), Component.literal(
							Lang.t("area_result", plan.beacons(), plan.columns(), plan.rows(), plan.spareX(), plan.spareZ())));
					Minecraft.getInstance().setScreenAndShow(create(parent));
				})
				.section(Lang.t("language"))
				.action(Lang.t("language"), () -> {
					c.language = Lang.next(c.language);
					c.save();
					Minecraft.getInstance().setScreenAndShow(create(parent));
				})
				.build(parent);
	}
}
