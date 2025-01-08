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
import messagesbase.messagesfromclient.ETerrain;

public class GeneratedHalfMap {

    private static final int ROWS = 10;
    private static final int COLUMNS = 5;
    private static final int TOTAL_CELLS = ROWS * COLUMNS;
    private static final double MIN_WATER_PERCENTAGE = 0.14;
    private static final double MIN_MOUNTAIN_PERCENTAGE = 0.10;
//    private static final  int MIN_MOUNTAINS = (int) Math.round((TOTAL_CELLS * MIN_MOUNTAIN_PERCENTAGE));
    private static final  int MIN_MOUNTAINS = 10;
//    private static final  int MIN_WATER = (int) Math.round((TOTAL_CELLS * MIN_WATER_PERCENTAGE));
    private static final  int MIN_WATER = 10;
	private static final Logger logger = LoggerFactory.getLogger(GeneratedHalfMap.class);
	
	private final MapValidator validator = new MapValidator();
	private final Random random = new Random();
	
	public Map<Coordinate,Field> generateValidMap(){
		
		Map<Coordinate,Field>halfMap = new HashMap<>();
		halfMap = initializeGrassFields(halfMap);
		halfMap = addTerrain2(halfMap,EField.WATER,MIN_WATER);
		halfMap = addTerrain2(halfMap,EField.MOUNTAIN,MIN_MOUNTAINS);
		halfMap = setCastleOnGrassField(halfMap);
		
		if(!validator.isMapValid(halfMap)) {
			return generateValidMap();
		}
		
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
	
	private Map<Coordinate, Field> addTerrain2(Map<Coordinate, Field>halfMap, EField chosenTerrain, int minRequeriedFields) {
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
	
	private Map<Coordinate, Field> addTerrain(Map<Coordinate, Field>halfMap, EField chosenTerrain, int minRequeriedFields) {
		
		    int placedCount = 0;
		    int randomIndex = 0;
		    
		    while (placedCount <= minRequeriedFields) {
		        // Determine valid coordinates for the chosen terrain
		        List<Coordinate> validCoordinates = new ArrayList<>();
		        if (chosenTerrain.equals(EField.MOUNTAIN)) {
		            for(Coordinate coord : halfMap.keySet()) {
		                if (canPlaceMountain(halfMap, coord)) { 
		                    validCoordinates.add(coord);
		                }
		                
		            };
		        } else {
		            validCoordinates = new ArrayList<>(halfMap.keySet());
		        }
		        
		        randomIndex = random.nextInt(validCoordinates.size()); 
		        Coordinate randomCoordinate = validCoordinates.get(randomIndex);  
		        halfMap.put(randomCoordinate, new Field(chosenTerrain, EFortPosition.NO_FORT, ETreasure.NO_TREASURE, EPlayerPosition.NO_PLAYER));
		        placedCount++; 
		    
		    }
		    
		    return halfMap;
		}
	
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

	    return count >= 4;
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
//	TODO: REMOVE INVALID NEIGHBOURS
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
