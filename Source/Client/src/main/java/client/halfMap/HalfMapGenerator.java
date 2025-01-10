package client.halfMap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.map.Coordinate;
import client.map.EField;
import client.map.EFortPosition;
import client.map.EPlayerPosition;
import client.map.ETreasure;
import client.map.Field;

public class HalfMapGenerator {

    private static final int ROWS = 10;
    private static final int COLUMNS = 5;
    private static final  int MIN_MOUNTAINS = 14;
    private static final  int MIN_WATER = 11;
	private static final Logger logger = LoggerFactory.getLogger(HalfMapGenerator.class);
	
	private final MapValidator validator = new MapValidator();
	private final Random random = new Random();
	
	public Map<Coordinate,Field> generateMap(){
		
		Map<Coordinate,Field>halfMap = new HashMap<>();
		halfMap = initializeGrassFields(halfMap);
		halfMap = addTerrain(halfMap,EField.WATER,MIN_WATER);
		halfMap = addTerrain(halfMap,EField.MOUNTAIN,MIN_MOUNTAINS);
		halfMap = setCastleOnGrassField(halfMap);
		
		logger.info("halfMap was generated");
		
		return halfMap;
	}
	
	/*
	 * the idea is to create a map with only grass fields first and then add the
	 * other fields into the map
	 */
	private Map<Coordinate,Field> initializeGrassFields(Map<Coordinate,Field> halfMap) {
		
		for (int myRows = 0; myRows < ROWS; myRows++) {
			for (int myColumns = 0; myColumns < COLUMNS; myColumns++) {
				Coordinate cord = new Coordinate(myRows, myColumns);
				Field field = new Field(EField.GRASS, EFortPosition.NO_FORT, ETreasure.NO_TREASURE,
						EPlayerPosition.NO_PLAYER);
				halfMap.put(cord, field);
			}
		}
		
		return halfMap;
	}
	
	private Map<Coordinate, Field> addTerrain(Map<Coordinate, Field>halfMap, EField chosenTerrain, int minRequeriedFields) {
		System.out.println("generating " +chosenTerrain.name());
	    int placedCount = 0;
	    
	    while (placedCount <= minRequeriedFields) {
	        Coordinate coord = new ArrayList<Coordinate>(halfMap.keySet()).get(random.nextInt(halfMap.size()-1));
	        if(chosenTerrain == EField.MOUNTAIN) {
	        	if(canPlaceMountain(halfMap, coord)) {
			        halfMap.put(coord, new Field(chosenTerrain, EFortPosition.NO_FORT, ETreasure.NO_TREASURE, EPlayerPosition.NO_PLAYER));
			        placedCount++; 	
	        	} 
	        } else if(chosenTerrain == EField.WATER) {
		        halfMap.put(coord, new Field(chosenTerrain, EFortPosition.NO_FORT, ETreasure.NO_TREASURE, EPlayerPosition.NO_PLAYER));
		        placedCount++; 	
	        }
	    }
	    
	    return halfMap;
	}
	
	/*
	 * i am trying to strategically put mouintains on places where they have grass neighbours so i can see more grass fields from them
	 * */
	private boolean canPlaceMountain(Map<Coordinate, Field> halfMap, Coordinate coord) {
		
	    List<Coordinate> neighbours = getNeighbors(coord,false);
	    List<Coordinate> cleaned = new ArrayList<>();
	    for(Coordinate cord: neighbours) {
	        if(validator.isWithinMapBounds(cord)) {
	        	cleaned.add(cord);
	        }
	    }
	    neighbours = cleaned;
	    
	    int count = 0;
	    for(Coordinate cord : neighbours) {
	      EField currentField = halfMap.get(cord).getTerrain();
	      if(currentField == EField.GRASS) {
	        count++;
	      }
	    }

	    return count > 4;
	}
	
	/*
	 * i am choosing a random grass field to put the fort on, if the field chosen is
	 * not grass, the function get's called again.
	 */
	private Map<Coordinate,Field> setCastleOnGrassField(Map<Coordinate,Field>halfMap) {
		
		int x = random.nextInt(ROWS);
		int y = random.nextInt(COLUMNS);
		Coordinate coord = new Coordinate(x, y);
		Field field = halfMap.get(coord);
		if (field.getTerrain() == EField.GRASS) {
			field.setFortPosition(EFortPosition.MY_FORT);
			field.setCastle();
		} 
		else {
			setCastleOnGrassField(halfMap);
		}
		return halfMap;
	}

	public static List<Coordinate> getNeighbors(Coordinate coord, boolean onlyReachable) {
	    int x = coord.getX();
	    int y = coord.getY();
	    
	    if (onlyReachable) {
	    	
	        return new ArrayList<>(Arrays.asList(
	            new Coordinate(x - 1, y), new Coordinate(x + 1, y),
	            new Coordinate(x, y - 1), new Coordinate(x, y + 1))
	        );  
	    }

        return new ArrayList<>(Arrays.asList(
	            new Coordinate(x - 1, y), new Coordinate(x + 1, y),
	            new Coordinate(x, y - 1), new Coordinate(x, y + 1),
	            new Coordinate(x+1,y-1), new Coordinate (x-1,y-1),
	            new Coordinate(x-1,y+1), new Coordinate(x+1,y+1))
	    );
	}
	
}
