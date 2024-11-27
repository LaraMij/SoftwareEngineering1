package halfMapGeneration_test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import halfMapGeneration.HalfMapGenerator;
import halfMapGeneration.MapValidator;
import mapData.Coordinate;
import mapData.EField;
import mapData.EFortPosition;
import mapData.EPlayerPosition;
import mapData.ETreasure;
import mapData.Field;

class MapValidatorTest {
    private HalfMapGenerator newHalfMap = new HalfMapGenerator();
    private MapValidator m = new MapValidator();
    private Map<Coordinate,Field>mapIsland = new HashMap<>();
    private Map<Coordinate,Field>mapNoIsland = new HashMap<>();
    
    private void createIsland() {
    	for(int myRows=0; myRows<10;myRows++) {
    		for(int myColumns=0;myColumns<5;myColumns++) {
    			Coordinate cord= new Coordinate(myRows,myColumns);
    			//Field(ETerrain terrain, EFortPosition fortPosition, ETreasureState treasureState, EPlayerPosition playerPosition)
    			Field field = new Field(EField.GRASS,EFortPosition.NO_FORT,ETreasure.NO_TREASURE,EPlayerPosition.NO_PLAYER);
    			mapIsland.put(cord,field);
    		}
    	}
    	Coordinate first= new Coordinate(2,0);
    	Coordinate s= new Coordinate(1,1);
    	Coordinate t= new Coordinate(2,2);
    	Coordinate f= new Coordinate(3,1);
    	Field field = new Field(EField.WATER,EFortPosition.NO_FORT,ETreasure.NO_TREASURE,EPlayerPosition.NO_PLAYER);
    	mapIsland.put(first, field);
    	mapIsland.put(s, field);
    	mapIsland.put(t, field);
    	mapIsland.put(f, field);
    }
    
    private void createIsland2() {
    	for(int myRows=0; myRows<10;myRows++) {
    		for(int myColumns=0;myColumns<5;myColumns++) {
    			Coordinate cord= new Coordinate(myRows,myColumns);
    			//Field(ETerrain terrain, EFortPosition fortPosition, ETreasureState treasureState, EPlayerPosition playerPosition)
    			Field field = new Field(EField.GRASS,EFortPosition.NO_FORT,ETreasure.NO_TREASURE,EPlayerPosition.NO_PLAYER);
    			mapIsland.put(cord,field);
    		}
    	}
    	Coordinate first= new Coordinate(2,0);
    	Coordinate s= new Coordinate(1,1);
    	Coordinate t= new Coordinate(2,2);
    	Coordinate f= new Coordinate(3,1);
    	Field field = new Field(EField.WATER,EFortPosition.NO_FORT,ETreasure.NO_TREASURE,EPlayerPosition.NO_PLAYER);
    	mapIsland.put(first, field);
    	mapIsland.put(s, field);
    	mapIsland.put(t, field);
    	mapIsland.put(f, field);
    }
    
    public void noIsland() {
    	for(int myRows=0; myRows<10;myRows++) {
    		for(int myColumns=0;myColumns<5;myColumns++) {
    			Coordinate cord= new Coordinate(myRows,myColumns);
    			//Field(ETerrain terrain, EFortPosition fortPosition, ETreasureState treasureState, EPlayerPosition playerPosition)
    			Field field = new Field(EField.GRASS,EFortPosition.NO_FORT,ETreasure.NO_TREASURE,EPlayerPosition.NO_PLAYER);
    			mapNoIsland.put(cord,field);
    		}
    	}
    }
	@Test
	void IslanFail() {
		createIsland();
		boolean result = m.isMapConnected(mapIsland);
		assertFalse(result);
	}

}
