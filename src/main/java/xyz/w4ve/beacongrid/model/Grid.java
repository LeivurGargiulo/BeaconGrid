package xyz.w4ve.beacongrid.model;

/**
 * A square grid of beacons that covers the plane with no gaps and no overlap.
 *
 * <p>A beacon with range {@code r} affects the block box inflated by {@code r} on every side, so
 * it covers {@code 2r + 1} blocks along each axis, centred on itself. Squares tile the plane, so
 * putting beacons {@code 2r + 1} apart is the sparsest grid with full coverage: no other layout of
 * square footprints needs fewer beacons per area.
 *
 * <p>Beacon positions are {@code anchor + k * spacing} on each axis. The cell of beacon {@code k}
 * spans block columns {@code [pos - r, pos + r]}, which is the render interval {@code [pos - r,
 * pos + r + 1)}.
 *
 * @param radius how far a beacon reaches, in blocks (vanilla: 20, 30, 40 or 50)
 * @param anchorX x of any one beacon
 * @param anchorZ z of any one beacon
 */
public record Grid(int radius, int anchorX, int anchorZ) {
	public static final int MAX_RADIUS = 1024;

	public Grid {
		if (radius < 1 || radius > MAX_RADIUS) {
			throw new IllegalArgumentException("radius must be 1.." + MAX_RADIUS + ": " + radius);
		}
	}

	public int spacing() {
		return 2 * radius + 1;
	}

	/** Index of the cell holding this block column, along one axis. */
	public int cellIndex(int coordinate, int anchor) {
		return Math.floorDiv(coordinate - anchor + radius, spacing());
	}

	public int cellX(int blockX) {
		return cellIndex(blockX, anchorX);
	}

	public int cellZ(int blockZ) {
		return cellIndex(blockZ, anchorZ);
	}

	public int beaconX(int cellX) {
		return anchorX + cellX * spacing();
	}

	public int beaconZ(int cellZ) {
		return anchorZ + cellZ * spacing();
	}

	/** Lowest block column of the cell, so the cell is {@code [min, min + spacing)}. */
	public int minX(int cellX) {
		return beaconX(cellX) - radius;
	}

	public int minZ(int cellZ) {
		return beaconZ(cellZ) - radius;
	}

	/**
	 * Blocks from this column to the nearest edge of its cell, along one axis. 0 means standing on
	 * the outermost column of the cell.
	 */
	public int edgeDistance(int coordinate, int anchor) {
		int offset = Math.floorMod(coordinate - anchor + radius, spacing());
		return Math.min(offset, spacing() - 1 - offset);
	}

	/**
	 * A plan for covering a rectangle of block columns, both corners inclusive.
	 *
	 * @param grid        the grid to build, anchored so the coverage is centred on the area
	 * @param columns     beacons along x
	 * @param rows        beacons along z
	 * @param spareX      uncovered-by-need blocks of coverage hanging over the area on x
	 * @param spareZ      same on z
	 */
	public record Plan(Grid grid, int columns, int rows, int spareX, int spareZ) {
		public long beacons() {
			return (long) columns * rows;
		}
	}

	/**
	 * Fewest beacons that cover the rectangle, with the grid centred on it so the overhang is
	 * split evenly between both sides.
	 *
	 * <p>The count is {@code ceil(width / spacing) * ceil(depth / spacing)} whatever the anchor, so
	 * centring changes where the beacons go, never how many there are.
	 */
	public static Plan cover(int radius, int x1, int z1, int x2, int z2) {
		int minX = Math.min(x1, x2);
		int maxX = Math.max(x1, x2);
		int minZ = Math.min(z1, z2);
		int maxZ = Math.max(z1, z2);
		int spacing = 2 * radius + 1;

		int width = maxX - minX + 1;
		int depth = maxZ - minZ + 1;
		int columns = Math.ceilDiv(width, spacing);
		int rows = Math.ceilDiv(depth, spacing);
		int spareX = columns * spacing - width;
		int spareZ = rows * spacing - depth;

		int anchorX = minX - spareX / 2 + radius;
		int anchorZ = minZ - spareZ / 2 + radius;
		return new Plan(new Grid(radius, anchorX, anchorZ), columns, rows, spareX, spareZ);
	}
}
