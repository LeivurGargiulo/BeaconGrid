package xyz.w4ve.beacongrid.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import xyz.w4ve.beacongrid.GridConfig;
import xyz.w4ve.beacongrid.model.Grid;

/** Three lines of text: the grid, where you are in it, and where the nearest beacon goes. */
public final class GridHud {
	private static final int WHITE = 0xFFFFFFFF;
	private static final int GREY = 0xFFAAAAAA;

	private GridHud() {
	}

	public static void render(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		GridConfig config = GridConfig.get();

		if (!config.enabled || !config.showHud || mc.player == null || mc.gui.hud.isHidden()
				|| mc.gui.screen() != null) {
			return;
		}

		Grid grid = config.grid();
		int x = mc.player.getBlockX();
		int z = mc.player.getBlockZ();
		int cellX = grid.cellX(x);
		int cellZ = grid.cellZ(z);
		int edge = Math.min(grid.edgeDistance(x, grid.anchorX()), grid.edgeDistance(z, grid.anchorZ()));

		String[] lines = {
				"BeaconGrid  radius " + grid.radius() + "  spacing " + grid.spacing(),
				"Cell " + cellX + ", " + cellZ + "  beacon at " + grid.beaconX(cellX) + ", " + grid.beaconZ(cellZ),
				"Offset " + (x - grid.beaconX(cellX)) + ", " + (z - grid.beaconZ(cellZ)) + "  edge " + edge + " away"
		};

		int top = 4;

		for (int i = 0; i < lines.length; i++) {
			graphics.text(mc.font, lines[i], 4, top + i * 10, i == 0 ? WHITE : GREY, true);
		}
	}
}
