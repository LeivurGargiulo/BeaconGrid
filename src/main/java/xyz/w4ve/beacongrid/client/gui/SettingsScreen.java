package xyz.w4ve.beacongrid.client.gui;

import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import xyz.w4ve.beacongrid.GridConfig;
import xyz.w4ve.beacongrid.model.Grid;

/**
 * The one settings screen: from Mod Menu, or from the key in game. Numbers are text boxes that
 * apply as you type (a half typed value is ignored until it parses), switches are buttons that
 * read their own state.
 */
public final class SettingsScreen extends Screen {
	private static final int COLUMN = 150;
	private static final int ROW = 24;
	private static final int LABEL = 0xFFFFFFFF;
	private static final int DIM = 0xFFAAAAAA;

	private final Screen parent;
	private final GridConfig config = GridConfig.get();

	private EditBox radius;
	private EditBox anchorX;
	private EditBox anchorZ;
	private EditBox yBox;
	private final EditBox[] area = new EditBox[4];
	private String areaResult = "";

	public SettingsScreen(Screen parent) {
		super(Component.literal("BeaconGrid"));
		this.parent = parent;
	}

	public static void open() {
		Minecraft mc = Minecraft.getInstance();
		mc.setScreenAndShow(new SettingsScreen(mc.gui.screen()));
	}

	@Override
	protected void init() {
		int left = width / 2 - COLUMN - 5;
		int right = width / 2 + 5;
		int y = 36;

		// Left column: the grid itself.
		radius = number(left, y, 70, config.radius, v -> config.radius = Math.clamp(v, 1, Grid.MAX_RADIUS), 1, Grid.MAX_RADIUS);
		anchorX = number(left, y + ROW, 70, config.anchorX, v -> config.anchorX = v, Integer.MIN_VALUE, Integer.MAX_VALUE);
		anchorZ = number(left + 80, y + ROW, 70, config.anchorZ, v -> config.anchorZ = v, Integer.MIN_VALUE, Integer.MAX_VALUE);
		addRenderableWidget(Button.builder(Component.literal("Beacon at my feet"), b -> {
			if (minecraft.player != null) {
				config.anchorX = minecraft.player.getBlockX();
				config.anchorZ = minecraft.player.getBlockZ();
				anchorX.setValue(Integer.toString(config.anchorX));
				anchorZ.setValue(Integer.toString(config.anchorZ));
			}
		}).bounds(left, y + ROW * 2, COLUMN, 20).build());

		addRenderableWidget(toggle(left, y + ROW * 3, "Follow my height", () -> config.followPlayerY,
				v -> config.followPlayerY = v));
		yBox = number(left, y + ROW * 4, 70, config.y, v -> config.y = v, -2048, 2048);

		// Cover an area: the fewest beacons, grid centred on it.
		int areaTop = y + ROW * 6;

		for (int i = 0; i < 4; i++) {
			area[i] = new EditBox(font, left + (i % 2) * 80, areaTop + (i / 2) * ROW, 70, 20, Component.literal("area"));
			area[i].setMaxLength(9);
			addRenderableWidget(area[i]);
		}

		addRenderableWidget(Button.builder(Component.literal("Cover this area"), b -> applyArea())
				.bounds(left, areaTop + ROW * 2, COLUMN, 20).build());

		// Right column: what is drawn.
		addRenderableWidget(toggle(right, y, "Overlay", () -> config.enabled, v -> config.enabled = v));
		addRenderableWidget(toggle(right, y + ROW, "Grid lines", () -> config.showGridLines, v -> config.showGridLines = v));
		addRenderableWidget(toggle(right, y + ROW * 2, "Beacon markers", () -> config.showBeaconMarkers, v -> config.showBeaconMarkers = v));
		addRenderableWidget(toggle(right, y + ROW * 3, "Tint my cell", () -> config.showCurrentCell, v -> config.showCurrentCell = v));
		addRenderableWidget(toggle(right, y + ROW * 4, "Info text", () -> config.showHud, v -> config.showHud = v));
		addRenderableWidget(toggle(right, y + ROW * 5, "See through terrain", () -> config.seeThrough, v -> config.seeThrough = v));

		number(right, y + ROW * 6 + 14, 70, config.rangeCells, v -> config.rangeCells = v, 0, 16);
		number(right + 80, y + ROW * 6 + 14, 70, config.maxDistance, v -> config.maxDistance = v, 16, 4096);
		number(right, y + ROW * 7 + 28, 70, config.markerHeight, v -> config.markerHeight = v, 1, 1024);

		addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
				.bounds(width / 2 - 100, height - 28, 200, 20).build());
	}

	/** A number box that writes through as soon as what is typed is a valid value in range. */
	private EditBox number(int x, int y, int w, int initial, IntConsumer set, int min, int max) {
		EditBox box = new EditBox(font, x, y, w, 20, Component.literal("number"));
		box.setMaxLength(9);
		box.setValue(Integer.toString(initial));
		box.setResponder(text -> {
			try {
				int value = Integer.parseInt(text);

				if (value >= min && value <= max) {
					set.accept(value);
				}
			} catch (NumberFormatException ignored) {
				// Half typed, such as "-" or "": wait for the rest.
			}
		});
		addRenderableWidget(box);
		return box;
	}

	private Button toggle(int x, int y, String label, BooleanSupplier get, java.util.function.Consumer<Boolean> set) {
		return Button.builder(text(label, get.getAsBoolean()), b -> {
			set.accept(!get.getAsBoolean());
			b.setMessage(text(label, get.getAsBoolean()));
		}).bounds(x, y, COLUMN, 20).build();
	}

	private static Component text(String label, boolean on) {
		return Component.literal(label + ": " + (on ? "on" : "off"));
	}

	private void applyArea() {
		int[] v = new int[4];

		for (int i = 0; i < 4; i++) {
			try {
				v[i] = Integer.parseInt(area[i].getValue());
			} catch (NumberFormatException e) {
				areaResult = "Fill in both corners (x z, x z)";
				return;
			}
		}

		Grid.Plan plan = Grid.cover(config.radius, v[0], v[1], v[2], v[3]);
		config.anchorX = plan.grid().anchorX();
		config.anchorZ = plan.grid().anchorZ();
		anchorX.setValue(Integer.toString(config.anchorX));
		anchorZ.setValue(Integer.toString(config.anchorZ));
		areaResult = plan.beacons() + " beacons (" + plan.columns() + " x " + plan.rows() + "), spare "
				+ plan.spareX() + " x " + plan.spareZ() + " blocks";
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		int left = width / 2 - COLUMN - 5;
		int right = width / 2 + 5;
		int y = 36;

		graphics.centeredText(font, title, width / 2, 12, LABEL);
		graphics.text(font, "Beacon radius  (spacing " + config.grid().spacing() + ")", left + 76, y + 6, DIM, false);
		graphics.text(font, "A beacon goes at X, Z", left, y + ROW - 10, DIM, false);
		graphics.text(font, "Fixed height", left + 76, y + ROW * 4 + 6, DIM, false);
		graphics.text(font, "Area corners: x1 z1 / x2 z2", left, y + ROW * 6 - 10, DIM, false);

		if (!areaResult.isEmpty()) {
			graphics.text(font, areaResult, left, y + ROW * 6 + ROW * 2 + 24, LABEL, false);
		}

		graphics.text(font, "Cells around you / max distance", right, y + ROW * 6 + 2, DIM, false);
		graphics.text(font, "Marker height", right, y + ROW * 7 + 16, DIM, false);
	}

	@Override
	public void onClose() {
		config.save();
		minecraft.setScreenAndShow(parent);
	}
}
