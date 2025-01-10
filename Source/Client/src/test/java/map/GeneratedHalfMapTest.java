package map;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import client.halfMap.HalfMapGenerator;
import client.map.Coordinate;
import client.map.EField;
import client.map.EFortPosition;
import client.map.Field;
import client.models.HalfMapModel;

class GeneratedHalfMapTest {

	private HalfMapModel halfMapModel;


	@BeforeEach
	void setUp() {
		this.halfMapModel = new HalfMapModel();
	}

	// Test for generateValidMap()
	@Test
	void testGenerateValidMap() {
		Map<Coordinate, Field> halfMap = halfMapModel.createNewHalfMap();

		assertNotNull(halfMap, "The generated half map should not be null.");
		assertFalse(halfMap.isEmpty(), "The generated half map should not be empty.");

		long grassCount = halfMap.values().stream().filter(field -> field.getTerrain() == EField.GRASS).count();
		long waterCount = halfMap.values().stream().filter(field -> field.getTerrain() == EField.WATER).count();
		long mountainCount = halfMap.values().stream().filter(field -> field.getTerrain() == EField.MOUNTAIN).count();

		assertTrue(grassCount >= 25, "The map must contain at least 25 GRASS fields.");
		assertTrue(waterCount >= 7, "The map must contain at least 7 WATER fields.");
		assertTrue(mountainCount >= 2, "The map must contain at least 5 MOUNTAIN fields.");

		boolean castleOnGrass = halfMap.values().stream().anyMatch(
				field -> field.getFortPosition() == EFortPosition.MY_FORT && field.getTerrain() == EField.GRASS);
		assertTrue(castleOnGrass, "The castle must be placed on a GRASS field.");
	}

	
	@Test
	void testGetNeighbors_OnlyReachable() {
		Coordinate coord = new Coordinate(2, 2);
		List<Coordinate> neighbors = HalfMapGenerator.getNeighbors(coord, true);
		
		assertEquals(4, neighbors.size(), "Only 4 reachable neighbors should be returned.");
		assertTrue(neighbors.contains(new Coordinate(1, 2)), "Neighbor up should be included.");
		assertTrue(neighbors.contains(new Coordinate(3, 2)), "Neighbor down should be included.");
		assertTrue(neighbors.contains(new Coordinate(2, 1)), "Neighbor left should be included.");
		assertTrue(neighbors.contains(new Coordinate(2, 3)), "Neighbor right should be included.");
	}

	
	@Test
	void testGetNeighbors_AllNeighbors() {
		Coordinate coord = new Coordinate(2, 2);
		List<Coordinate> neighbors = HalfMapGenerator.getNeighbors(coord, false);

		assertEquals(8, neighbors.size(), "All 8 neighboring coordinates should be returned.");
		assertTrue(neighbors.contains(new Coordinate(1, 1)), "Top-left diagonal neighbor should be included.");
		assertTrue(neighbors.contains(new Coordinate(1, 2)), "Neighbor up should be included.");
		assertTrue(neighbors.contains(new Coordinate(1, 3)), "Top-right diagonal neighbor should be included.");
		assertTrue(neighbors.contains(new Coordinate(2, 1)), "Neighbor left should be included.");
		assertTrue(neighbors.contains(new Coordinate(2, 3)), "Neighbor right should be included.");
		assertTrue(neighbors.contains(new Coordinate(3, 1)), "Bottom-left diagonal neighbor should be included.");
		assertTrue(neighbors.contains(new Coordinate(3, 2)), "Neighbor down should be included.");
		assertTrue(neighbors.contains(new Coordinate(3, 3)), "Bottom-right diagonal neighbor should be included.");
	}

}
