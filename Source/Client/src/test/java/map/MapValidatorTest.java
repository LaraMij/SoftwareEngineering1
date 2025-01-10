package map;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import client.halfMap.HalfMapGenerator;
import client.halfMap.MapValidator;
import client.map.Coordinate;
import client.map.EField;
import client.map.EFortPosition;
import client.map.EPlayerPosition;
import client.map.ETreasure;
import client.map.Field;
import client.models.HalfMapModel;
import client.notifications.Notification;

public class MapValidatorTest {
 
    private MapValidator mapValidator;
    private HalfMapModel halfMapModel = new HalfMapModel();
    private Map<Coordinate, Field> mapIsland;   // Invalid map with island
    private Map<Coordinate, Field> validMap;   // Valid map 


    @BeforeEach
    void setUp() {
        mapValidator = new MapValidator();
        mapIsland = new HashMap<>();
        validMap = new HashMap<>();
    }

    // Create an invalid map with an island 
    private void createInvalidIslandMap() {
       mapIsland = halfMapModel.createNewHalfMap();
   		Coordinate firstWaterField= new Coordinate(2,0);
   		Coordinate secondWaterField= new Coordinate(1,1);
   		Coordinate thirdWaterField= new Coordinate(2,2);
   		Coordinate fourthWaterField= new Coordinate(3,1);
   		Field field = new Field(EField.WATER,EFortPosition.NO_FORT,ETreasure.NO_TREASURE,EPlayerPosition.NO_PLAYER);
   		mapIsland.put(firstWaterField, field);
   		mapIsland.put(secondWaterField, field);
   		mapIsland.put(thirdWaterField, field);
   		mapIsland.put(fourthWaterField, field);
    }

    // Create a valid map
    private void createValidMap() {
       this.validMap = halfMapModel.createNewHalfMap();
    }

    @Test
    void testInvalidIslandMapFailsValidation() {
        createInvalidIslandMap();
        Notification isValid = mapValidator.isMapValid(mapIsland);
        assertFalse(!isValid.hasError(), "The map with an island should fail validation.");
    }

    @Test
    void testValidMapPassesValidation() {
        createValidMap();
        Notification isValid = mapValidator.isMapValid(validMap);
        assertTrue(!isValid.hasError(), "The valid map should pass validation.");
    }
    
    @Test
    void testValidCoordinateChecker() {
    	//should return true for a valid halfmap coordinate
    	mapValidator.isWithinMapBounds(new Coordinate(1,1));
    } 
}