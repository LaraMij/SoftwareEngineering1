package map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.junit.Test;
import client.map.ClientMap;
import client.map.Coordinate;
import client.map.EField;
import client.map.EFortPosition;
import client.map.EPlayerPosition;
import client.map.ETreasure;
import client.map.Field;
import client.map.MapSplitter;
import client.models.GameProperties;
import client.models.HalfMapModel;

public class MapSplitterTest {

	@Test
	public void testGetHalf() {
		GameProperties gamePropertiesMocked = mock(GameProperties.class);
		ClientMap clientMapMocked = mock(ClientMap.class);
		Coordinate myPlayerPosition = new Coordinate(1, 1);

		when(gamePropertiesMocked.getMyPlayerPosition()).thenReturn(myPlayerPosition);

		Map<Coordinate, Field> clientMap = new HashMap<>();
		for (int x = 0; x < 10; x++) {
			for (int y = 0; y < 5; y++) {
				clientMap.put(new Coordinate(x, y), new Field(EField.GRASS, EFortPosition.NO_FORT,
						ETreasure.NO_TREASURE, EPlayerPosition.NO_PLAYER));
			}
		}
		when(clientMapMocked.getClientMap()).thenReturn(clientMap);
		when(gamePropertiesMocked.getCurrentMap()).thenReturn(clientMapMocked);

		MapSplitter halfMapSplitter = new MapSplitter(); 

		Set<Coordinate> resultMyHalf = halfMapSplitter.getHalf(gamePropertiesMocked, false, false); 
		Set<Coordinate> resultEnemyHalf = halfMapSplitter.getHalf(gamePropertiesMocked, true, true); 

		assertNotNull(resultMyHalf, "My half map should not be null.");
		assertNotNull(resultEnemyHalf, "Enemy half map should not be null.");
		assertTrue(resultMyHalf.size() > 0, "My half map should have coordinates.");
		assertTrue(resultEnemyHalf.size() > 0, "Enemy half map should have coordinates.");
	}

	public static ClientMap createCustomMap() {

		HalfMapModel halfMapModel = new HalfMapModel();
		Map<Coordinate, Field> customHalfMap = new HashMap<>();
		Map<Coordinate, Field> customHalfMap2 = new HashMap<>();
		Map<Coordinate, Field> customMap = new HashMap<>();
		customHalfMap = halfMapModel.createNewHalfMap();
		customHalfMap2 = halfMapModel.createNewHalfMap();

		for (Map.Entry<Coordinate, Field> entry : customHalfMap.entrySet()) {
			Coordinate originalCoord = entry.getKey();
			Coordinate newCoord = new Coordinate(originalCoord.getX(), originalCoord.getY());
			customMap.put(newCoord, entry.getValue());
		}

		for (Map.Entry<Coordinate, Field> entry : customHalfMap2.entrySet()) {
			Coordinate originalCoord = entry.getKey();
			Coordinate newCoord = new Coordinate(originalCoord.getX(), originalCoord.getY() + 5); // Shift rows by 10
			customMap.put(newCoord, entry.getValue());
		}

		Coordinate start = new Coordinate(1, 1);
		Coordinate goal = new Coordinate(0, 1); // left
		Field startField = new Field(EField.MOUNTAIN, EFortPosition.NO_FORT, ETreasure.NO_TREASURE,
				EPlayerPosition.MY_PLAYER);
		Field goalField = new Field(EField.GRASS, EFortPosition.NO_FORT, ETreasure.MY_TREASURE,
				EPlayerPosition.NO_PLAYER);
		customMap.put(start, startField);
		customMap.put(goal, goalField);

		ClientMap customFullMap = new ClientMap(customMap, 10, 10);
		for (int y = 0; y < 10; y++) {
			for (int x = 0; x < 10; x++) {
				Coordinate coord = new Coordinate(x, y);
				Field field = customMap.get(coord);
				System.out.print((field != null ? field.getTerrain() : "EMPTY") + " ");
			}
			System.out.println();
		}

		return customFullMap;
	}
}
