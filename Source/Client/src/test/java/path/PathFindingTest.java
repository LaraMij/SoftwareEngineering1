package path;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

import client.map.ClientMap;
import client.map.Coordinate;
import client.map.EField;
import client.map.EFortPosition;
import client.map.EPlayerPosition;
import client.map.ETreasure;
import client.map.Field;
import client.movement.PathFinder;

public class PathFindingTest {

	private final PathFinder pathFinder = new PathFinder();

	private final Map<Coordinate, Field> map = new HashMap<>();
	private Set<Coordinate> visited = new HashSet<>();
	private Set<Coordinate> mapCoord = new HashSet<>();
	private Coordinate me = new Coordinate(0, 0);
	private Coordinate trasure = new Coordinate(4, 1);

	private void createGrassMap() {
		for (int myRows = 0; myRows < 10; myRows++) {
			for (int myColumns = 0; myColumns < 5; myColumns++) {
				Coordinate cord = new Coordinate(myRows, myColumns);
				Field field = new Field(EField.GRASS, EFortPosition.NO_FORT, ETreasure.NO_TREASURE,
						EPlayerPosition.NO_PLAYER);
				map.put(cord, field);
			}
		}
		Coordinate me = new Coordinate(0, 0);
		Field fieldM = new Field(EField.GRASS, EFortPosition.NO_FORT, ETreasure.NO_TREASURE, EPlayerPosition.MY_PLAYER);
		map.put(me, fieldM);
		Coordinate trasure = new Coordinate(4, 1);
		Field fieldT = new Field(EField.GRASS, EFortPosition.NO_FORT, ETreasure.MY_TREASURE, EPlayerPosition.NO_PLAYER);
		map.put(trasure, fieldT);
		Coordinate firstCoord = new Coordinate(2, 0);
		Coordinate secondCoord = new Coordinate(1, 1);
		Coordinate thirdCoord = new Coordinate(2, 2);
		Coordinate fourthCoord = new Coordinate(3, 1);
		Field field = new Field(EField.MOUNTAIN, EFortPosition.NO_FORT, ETreasure.NO_TREASURE,
				EPlayerPosition.NO_PLAYER);
		map.put(firstCoord, field);
		map.put(secondCoord, field);
		map.put(thirdCoord, field);
		map.put(fourthCoord, field);
	}

	public void fillMapCoord() {
		for (int myRows = 0; myRows < 10; myRows++) {
			for (int myColumns = 0; myColumns < 5; myColumns++) {
				Coordinate cord = new Coordinate(myRows, myColumns);
				mapCoord.add(cord);
			}
		}
	}

	@Test
	public void checkIfCanFindTreasure() {
		createGrassMap();
		ClientMap cmap = new ClientMap(map, 10, 5);
		fillMapCoord();
		List<Coordinate> restult = pathFinder.calculateShortestPath(cmap, me, trasure, mapCoord, visited);
		assertTrue(restult.getLast().equals(trasure));
	}

}