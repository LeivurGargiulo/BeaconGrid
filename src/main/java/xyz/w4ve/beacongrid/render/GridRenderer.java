package xyz.w4ve.beacongrid.render;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import xyz.w4ve.beacongrid.GridConfig;
import xyz.w4ve.beacongrid.model.Grid;

/**
 * Draws the grid around the camera: lines on a plane, a column and an outline on each beacon
 * position, and a tint on the cell you stand in.
 *
 * <p>Cost is bounded by the settings, not by the world. Only the cells in a small window around
 * the camera are visited, every line is a handful of vertices whatever its length, and nothing
 * reads a block. Vertices are written relative to the camera, so far from the origin the
 * float coordinates stay precise.
 */
public final class GridRenderer {
	private GridRenderer() {
	}

	public static void render(LevelRenderContext context) {
		GridConfig config = GridConfig.get();
		Minecraft mc = Minecraft.getInstance();

		if (!config.enabled || mc.player == null || mc.level == null) {
			return;
		}

		boolean lines = config.showGridLines;
		boolean markers = config.showBeaconMarkers;
		boolean fill = config.showCurrentCell;

		if (!lines && !markers && !fill) {
			return;
		}

		PoseStack stack = context.poseStack();

		if (stack == null) {
			return;
		}

		Vec3 camera = mc.gameRenderer.mainCamera().position();
		Grid grid = config.grid();
		double planeY = (config.followPlayerY ? Math.floor(mc.player.getY()) : config.y) + 0.02;
		Matrix4f matrix = stack.last().pose();

		Frame frame = new Frame(grid, config, camera, planeY, matrix);

		if (fill || markers) {
			drawFaces(frame, fill, markers, mc);
		}

		if (lines || markers) {
			drawLines(frame, lines, markers);
		}
	}

	/** Everything one frame's drawing needs, so the methods below do not carry ten parameters. */
	private record Frame(Grid grid, GridConfig config, Vec3 camera, double planeY, Matrix4f matrix) {
		/** Cell index range around the camera, inclusive, clamped by the draw distance. */
		int firstCellX() {
			return grid.cellX(floor(camera.x - config.maxDistance)) ;
		}

		int lastCellX() {
			return grid.cellX(floor(camera.x + config.maxDistance));
		}

		int firstCellZ() {
			return grid.cellZ(floor(camera.z - config.maxDistance));
		}

		int lastCellZ() {
			return grid.cellZ(floor(camera.z + config.maxDistance));
		}

		int centreCellX() {
			return grid.cellX(floor(camera.x));
		}

		int centreCellZ() {
			return grid.cellZ(floor(camera.z));
		}

		float rx(double worldX) {
			return (float) (worldX - camera.x);
		}

		float ry(double worldY) {
			return (float) (worldY - camera.y);
		}

		float rz(double worldZ) {
			return (float) (worldZ - camera.z);
		}
	}

	private static int floor(double value) {
		return (int) Math.floor(value);
	}

	/** Cells to visit along x: the window around the camera, intersected with the draw distance. */
	private static int[] windowX(Frame f) {
		int c = f.centreCellX();
		int range = f.config().rangeCells;
		return new int[] { Math.max(c - range, f.firstCellX()), Math.min(c + range, f.lastCellX()) };
	}

	private static int[] windowZ(Frame f) {
		int c = f.centreCellZ();
		int range = f.config().rangeCells;
		return new int[] { Math.max(c - range, f.firstCellZ()), Math.min(c + range, f.lastCellZ()) };
	}

	private static void drawFaces(Frame f, boolean fill, boolean markers, Minecraft mc) {
		GridConfig config = f.config();
		Grid grid = f.grid();
		BufferBuilder buffer = Pipelines.begin(PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_COLOR);
		boolean any = false;

		if (fill) {
			int cx = f.centreCellX();
			int cz = f.centreCellZ();
			float x0 = f.rx(grid.minX(cx));
			float z0 = f.rz(grid.minZ(cz));
			Shapes.flat(buffer, f.matrix(), x0, f.ry(f.planeY()), z0, x0 + grid.spacing(), z0 + grid.spacing(),
					GridConfig.parseColor(config.currentCellColor), config.fillOpacity);
			any = true;
		}

		if (markers) {
			int[] wx = windowX(f);
			int[] wz = windowZ(f);
			int color = GridConfig.parseColor(config.markerColor);
			float y0 = f.ry(f.planeY());
			float y1 = y0 + config.markerHeight;

			for (int i = wx[0]; i <= wx[1]; i++) {
				for (int j = wz[0]; j <= wz[1]; j++) {
					float x = f.rx(grid.beaconX(i));
					float z = f.rz(grid.beaconZ(j));
					Shapes.column(buffer, f.matrix(), x + 0.3f, y0, z + 0.3f, x + 0.7f, y1, z + 0.7f,
							color, 0.55f);
					any = true;
				}
			}
		}

		finish(buffer, any, config.seeThrough ? Pipelines.FACES_SEE_THROUGH : Pipelines.FACES);
	}

	private static void drawLines(Frame f, boolean lines, boolean markers) {
		GridConfig config = f.config();
		Grid grid = f.grid();
		Shapes.lineWidth(config.lineWidth);
		BufferBuilder buffer = Pipelines.begin(PrimitiveTopology.LINES,
				DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH);
		boolean any = false;
		int[] wx = windowX(f);
		int[] wz = windowZ(f);
		float y = f.ry(f.planeY());

		if (lines && wx[0] <= wx[1] && wz[0] <= wz[1]) {
			int color = GridConfig.parseColor(config.lineColor);
			float alpha = config.lineOpacity;
			// Each border is one long line across the window, not one rectangle per cell, so a
			// window of N by M cells is N + M + 2 lines rather than 4 N M.
			float zStart = f.rz(grid.minZ(wz[0]));
			float zEnd = f.rz(grid.minZ(wz[1] + 1));
			float xStart = f.rx(grid.minX(wx[0]));
			float xEnd = f.rx(grid.minX(wx[1] + 1));

			for (int i = wx[0]; i <= wx[1] + 1; i++) {
				float x = f.rx(grid.minX(i));
				Shapes.line(buffer, f.matrix(), x, y, zStart, x, y, zEnd, color, alpha);
			}

			for (int j = wz[0]; j <= wz[1] + 1; j++) {
				float z = f.rz(grid.minZ(j));
				Shapes.line(buffer, f.matrix(), xStart, y, z, xEnd, y, z, color, alpha);
			}

			any = true;
		}

		if (markers) {
			int color = GridConfig.parseColor(config.markerColor);

			for (int i = wx[0]; i <= wx[1]; i++) {
				for (int j = wz[0]; j <= wz[1]; j++) {
					Shapes.blockOutline(buffer, f.matrix(), f.rx(grid.beaconX(i)), y, f.rz(grid.beaconZ(j)),
							color, 1.0f);
					any = true;
				}
			}
		}

		finish(buffer, any, config.seeThrough ? Pipelines.LINES_SEE_THROUGH : Pipelines.LINES);
	}

	private static void finish(BufferBuilder buffer, boolean any,
			com.mojang.renderpearl.api.pipeline.RenderPipeline pipeline) {
		MeshData mesh = buffer.build();

		if (mesh == null) {
			return;
		}

		if (any) {
			Pipelines.draw(pipeline, mesh);
		} else {
			mesh.close();
		}
	}
}
