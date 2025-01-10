package views;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import client.map.ClientMap;
import client.map.Coordinate;
import client.map.EField;
import client.map.EFortPosition;
import client.map.EPlayerPosition;
import client.map.ETreasure;
import client.map.Field;
import client.models.HalfMapModel;
import client.views.GameSmileys;
import client.views.MapPrinter;

class MapPrinterTest {

	private MapPrinter mapPrinter = new MapPrinter();
	private HalfMapModel halfMapModel = new HalfMapModel();
	private Map<Coordinate, Field> halfMap;
	private Map<Coordinate, Field> fullMap;

	@BeforeEach
	void setUp() {
		mapPrinter = new MapPrinter();
		halfMap = halfMapModel.createNewHalfMap();
		fullMap = createFullMap();
	}

	private Map<Coordinate, Field> createFullMap() {
		Map<Coordinate, Field> map = new HashMap<>();

		for (int myRows = 0; myRows < 10; myRows++) {
			for (int myColumns = 0; myColumns < 5; myColumns++) {
				Coordinate cord = new Coordinate(myRows, myColumns);
				Field field = new Field(EField.GRASS, EFortPosition.NO_FORT, ETreasure.NO_TREASURE,
						EPlayerPosition.NO_PLAYER);
				map.put(cord, field);
			}
		}

		return map;
	}

	@Test
	void testPrintHalfMap_NotEmpty() {
		String printedMap = mapPrinter.printHalfMap(halfMap);
		assertFalse(printedMap.isEmpty(), "The printed half map should not be empty.");
	}

	@ParameterizedTest
	@CsvSource({ "GRASS, \u001B[42m", "WATER, \u001B[44m" })
	void testPrintHalfMap_NotEmpty_WithField(String fieldType, String expectedColor) {
		Map<Coordinate, Field> halfMap = new HashMap<>();
		EField terrain = EField.valueOf(fieldType);
		halfMap.put(new Coordinate(0, 0),
				new Field(terrain, EFortPosition.NO_FORT, ETreasure.NO_TREASURE, EPlayerPosition.NO_PLAYER));
		String printedMap = mapPrinter.printHalfMap(halfMap);
		assertFalse(printedMap.isEmpty(), "The printed map should not be empty.");
		assertTrue(printedMap.contains(expectedColor),
				"The printed map should contain the correct color for " + fieldType);
	}

	@Test
	void testPrintFullMap_ContainsEnemyCastle() {
		Coordinate treasureCoord = new Coordinate(2, 2);
		fullMap.put(new Coordinate(3, 3),
				new Field(EField.GRASS, EFortPosition.ENEMY_FORT, ETreasure.NO_TREASURE, EPlayerPosition.NO_PLAYER));
		ClientMap newClientMap = new ClientMap(fullMap, 10, 5);
		String printedMap = mapPrinter.printMap(newClientMap, treasureCoord);
		assertTrue(printedMap.contains(GameSmileys.ENEMY_FORT.getEmoji()),
				"The printed map should contain the enemy fort emoji.");
	}

	@Test
	void testPrintHalfMap_ContainsGreenForGrass() {
		halfMap.put(new Coordinate(1, 1),
				new Field(EField.GRASS, EFortPosition.NO_FORT, ETreasure.NO_TREASURE, EPlayerPosition.NO_PLAYER));

		String printedMap = mapPrinter.printHalfMap(halfMap);
		assertTrue(printedMap.contains("\u001B[42m"),
				"The printed map should contain the green background color for grass.");
	}

	@ParameterizedTest
	@CsvSource({ "1, 1, GRASS, \u001B[42m", // Green background for grass
		"2, 2, WATER, \u001B[44m", // Blue background for water
		"3, 3, MOUNTAIN, \u001B[43m" // Yellow background for mouintain
	})
	void testPrintHalfMap_ContainsCorrectColorForTerrain(int x, int y, String fieldType, String expectedColor) {
		Map<Coordinate, Field> halfMap = new HashMap<>();
		EField terrain = EField.valueOf(fieldType);
		halfMap.put(new Coordinate(x, y),
				new Field(terrain, EFortPosition.NO_FORT, ETreasure.NO_TREASURE, EPlayerPosition.NO_PLAYER));
		String printedMap = mapPrinter.printHalfMap(halfMap);

		assertTrue(printedMap.contains(expectedColor),
				"The printed map should contain the correct background color for " + fieldType + ".");
	}
}
	

