package xyz.w4ve.beacongrid.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class GridTest {
	@Test
	void vanillaLevelFourSpacingIs101() {
		assertEquals(101, new Grid(50, 0, 0).spacing());
	}

	@Test
	void cellsTileWithNoGapOrOverlap() {
		Grid grid = new Grid(20, 7, -13);

		for (int x = -500; x < 500; x++) {
			int cell = grid.cellX(x);
			int min = grid.minX(cell);
			assertEquals(true, x >= min && x < min + grid.spacing(), "x=" + x);
			// A column belongs to exactly one cell: its neighbours must not contain it.
			assertEquals(false, x >= grid.minX(cell + 1) && x < grid.minX(cell + 1) + grid.spacing());
			assertEquals(false, x >= grid.minX(cell - 1) && x < grid.minX(cell - 1) + grid.spacing());
		}
	}

	@Test
	void beaconSitsInTheMiddleOfItsOwnCell() {
		Grid grid = new Grid(50, 100, 200);
		assertEquals(0, grid.cellX(100));
		assertEquals(0, grid.cellZ(200));
		assertEquals(1, grid.cellX(100 + 101));
		assertEquals(-1, grid.cellX(100 - 51));
		assertEquals(0, grid.cellX(100 - 50));
		assertEquals(0, grid.cellX(100 + 50));
		assertEquals(1, grid.cellX(100 + 51));
	}

	@Test
	void edgeDistanceIsZeroOnTheOutermostColumns() {
		Grid grid = new Grid(50, 0, 0);
		assertEquals(0, grid.edgeDistance(-50, 0));
		assertEquals(0, grid.edgeDistance(50, 0));
		assertEquals(50, grid.edgeDistance(0, 0));
		assertEquals(0, grid.edgeDistance(151, 0));
	}

	@Test
	void coverUsesTheMinimumCountAndStaysInsideTheCoverage() {
		Grid.Plan plan = Grid.cover(50, 0, 0, 999, 499);
		assertEquals(10, plan.columns());
		assertEquals(5, plan.rows());
		assertEquals(50, plan.beacons());

		// Every corner of the area must fall inside a cell the plan actually builds.
		Grid grid = plan.grid();
		int firstX = grid.cellX(0);
		int lastX = grid.cellX(999);
		assertEquals(plan.columns(), lastX - firstX + 1);
		int firstZ = grid.cellZ(0);
		int lastZ = grid.cellZ(499);
		assertEquals(plan.rows(), lastZ - firstZ + 1);
	}

	@Test
	void coverAcceptsCornersInAnyOrder() {
		assertEquals(Grid.cover(30, 0, 0, 200, 100), Grid.cover(30, 200, 100, 0, 0));
	}

	@Test
	void exactFitHasNoSpare() {
		Grid.Plan plan = Grid.cover(10, 0, 0, 20, 20);
		assertEquals(1, plan.beacons());
		assertEquals(0, plan.spareX());
	}

	@Test
	void rejectsNonsenseRadius() {
		assertThrows(IllegalArgumentException.class, () -> new Grid(0, 0, 0));
		assertThrows(IllegalArgumentException.class, () -> new Grid(Grid.MAX_RADIUS + 1, 0, 0));
	}
}
