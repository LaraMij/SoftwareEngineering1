package map;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import client.map.ClientMap;
import client.map.Coordinate;
import client.map.EField;
import client.map.EFortPosition;
import client.map.EPlayerPosition;
import client.map.ETreasure;
import client.map.Field;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class ClientMapTest {

    private ClientMap clientMap;
    private Map<Coordinate, Field> mapData;
    private ClientMap emptyMap;

    @BeforeEach
    void setUp() {
        mapData = new HashMap<>();
        mapData.put(new Coordinate(0, 0), new Field(EField.GRASS, EFortPosition.NO_FORT, ETreasure.NO_TREASURE, EPlayerPosition.MY_PLAYER));
        mapData.put(new Coordinate(1, 1), new Field(EField.GRASS, EFortPosition.NO_FORT, ETreasure.MY_TREASURE, EPlayerPosition.NO_PLAYER));
        mapData.put(new Coordinate(2, 2), new Field(EField.GRASS, EFortPosition.ENEMY_FORT, ETreasure.NO_TREASURE, EPlayerPosition.NO_PLAYER));

        clientMap = new ClientMap(mapData, 5, 5);  
        emptyMap = new ClientMap();
    }

    @Test
    void testGetRowsAndColumns() {
        assertEquals(5, clientMap.getRows(), "The number of rows should be 5.");
        assertEquals(5, clientMap.getColumns(), "The number of columns should be 5.");
    }

    @Test
    void testGetClientMap() {
        assertEquals(mapData, clientMap.getClientMap(), "The client map data should match the provided map.");
    }

    @Test
    void testGetMyPlayerPosition() {
        Coordinate myPlayerPosition = clientMap.getMyPlayerPosition();
        assertNotNull(myPlayerPosition, "My player's position should not be null.");
        assertEquals(new Coordinate(0, 0), myPlayerPosition, "My player's position should be at (0, 0).");
    }

    @Test
    void testGetTreasurePosition() {
        Optional<Coordinate> treasurePosition = clientMap.getTreasurePosition();
        assertTrue(treasurePosition.isPresent(), "The treasure position should be present.");
        assertEquals(new Coordinate(1, 1), treasurePosition.get(), "The treasure should be at (1, 1).");
    }

    @Test
    void testGetTreasurePositionWhenNoTreasure() {
        ClientMap noTreasureMap = new ClientMap(new HashMap<>(), 5, 5); 
        Optional<Coordinate> treasurePosition = noTreasureMap.getTreasurePosition();
        assertFalse(treasurePosition.isPresent(), "The treasure position should be empty if no treasure is present.");
    }

    @Test
    void testGetEnemyCastlePosition() {
        Optional<Coordinate> enemyCastlePosition = clientMap.getEnemyCastlePosition();
        assertTrue(enemyCastlePosition.isPresent(), "The enemy castle position should be present.");
        assertEquals(new Coordinate(2, 2), enemyCastlePosition.get(), "The enemy castle should be at (2, 2).");
    }

    @Test
    void testGetEnemyCastlePositionWhenNoCastle() {
        ClientMap noCastleMap = new ClientMap(new HashMap<>(), 5, 5);  
        Optional<Coordinate> enemyCastlePosition = noCastleMap.getEnemyCastlePosition();
        assertFalse(enemyCastlePosition.isPresent(), "The enemy castle position should be empty if no castle is present.");
    }

    @Test
    void testIsCoordinateInMapBorders() {
        assertTrue(clientMap.isCoordinateInMapBorders(new Coordinate(0, 0)), "Coordinate (0, 0) should be within borders.");
        assertTrue(clientMap.isCoordinateInMapBorders(new Coordinate(4, 4)), "Coordinate (4, 4) should be within borders.");
        assertFalse(clientMap.isCoordinateInMapBorders(new Coordinate(5, 5)), "Coordinate (5, 5) should be outside borders.");
        assertFalse(clientMap.isCoordinateInMapBorders(new Coordinate(-1, 0)), "Negative coordinates should be outside borders.");
    }
    
    @Test
    void testCoordinatesToString() {
    	Coordinate coord = new Coordinate(0,0);
    	assertFalse(mapData.get(coord).toString().isEmpty(), "To String shouldn't return an empty string");
    }
   
    @Test
    void testCustomCoordinateToString() {
    	Coordinate coord = new Coordinate(0,0);
    	assertFalse(mapData.get(coord).toString().isEmpty(), "Custom to String shouldn't return an empty string");
    }
    
    @Test
    void testSizeOfEmptyMap() {
    	boolean isEmpty = this.emptyMap.getColumns() == 0 && this.emptyMap.getRows() == 0;
    	assertTrue(isEmpty, "Row and clumn sizes should be zero for a map created with the empty constructor");
    }
}

