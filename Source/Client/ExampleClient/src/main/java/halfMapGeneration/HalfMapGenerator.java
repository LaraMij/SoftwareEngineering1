package halfMapGeneration;

import mapData.Field;
import mapData.ClientMap;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

import mapData.Coordinate;
import mapData.EFortPosition;
import mapData.EPlayerPosition;
import mapData.EField;
import mapData.ETreasure;

public class HalfMapGenerator {

	private static int rows = 10;
	private static int columns = 5;
	private int totalCells = rows * columns;
	private double minWaterPrecentage = 0.14;
	private double minMountainPrecentage = 0.10;
	static int watercount = 0;
	static int mouintaincount = 0;
	static int fieldcount = 0;
	private MapValidator validator = new MapValidator();
	private final int minMountains = (int) Math.round((totalCells * minMountainPrecentage));
	private final int minWater = (int) Math.round((totalCells * minWaterPrecentage));
	public Map<Coordinate, Field> generatedHalfMap = new HashMap<>();
	private Random random = new Random();
	private static Logger logger = LoggerFactory.getLogger(HalfMapGenerator.class);

	public void generateHalfMap() {
		mapWithOnlyGrassFields();
		addOtherFieldsToMap(EField.WATER, minWater);
		addOtherFieldsToMap(EField.MOUNTAIN, minMountains);
		setCastleOnGrassField();
		boolean isMapValid = validator.checkIfCornersAreWalkable(generatedHalfMap);
		boolean isEnoughWater = validator.isEnoughWater(generatedHalfMap);
		boolean isEnoughMount = validator.isEnoughMouintains(generatedHalfMap);
		boolean isIslandPresent = validator.isMapConnected(generatedHalfMap);
		boolean isEnoughGrass = validator.isEnoughGrass(generatedHalfMap);
		if (!isMapValid || !isEnoughMount || !isEnoughWater || !isIslandPresent || !isEnoughGrass) {
			generateHalfMap();
		}

		// printMap();

		// return generatedHalfMap;
	}

	/*
	 * the idea is to create a map with only grass fields first and then add the
	 * other fields into the map
	 */
	public void mapWithOnlyGrassFields() {
		for (int myRows = 0; myRows < rows; myRows++) {
			for (int myColumns = 0; myColumns < columns; myColumns++) {
				Coordinate cord = new Coordinate(myRows, myColumns);
				// Field(ETerrain terrain, EFortPosition fortPosition, ETreasureState
				// treasureState, EPlayerPosition playerPosition)
				Field field = new Field(EField.GRASS, EFortPosition.NO_FORT, ETreasure.NO_TREASURE,
						EPlayerPosition.NO_PLAYER);
				generatedHalfMap.put(cord, field);
				fieldcount++;
			}
		}
		logger.trace("all fields" + fieldcount);
	}

	/*
	 * here i am adding the rest of the fields, mountain and water and making sure
	 * that the minimum amount is added
	 */
	public void addOtherFieldsToMap(EField chosenTerrain, int minRequeriedFields) {
		int placedCount = 0;
		// it keeps generating cards with wrong amount of water and mouintain fields so
		// i am trying to go around it a bit
		int minFields = minRequeriedFields + 1;
		/*
		if (chosenTerrain == EField.MOUNTAIN) {
			minFields = 15;
		} */
        if(chosenTerrain == EField.MOUNTAIN) {
        	minFields=15;
        	while (placedCount <= minFields) {
    			int x = random.nextInt(rows);
    			int y = random.nextInt(columns);

    			Coordinate coord = new Coordinate(x, y);
    			if(canPlaceMouintain(coord)) {
    			generatedHalfMap.put(coord,
    					new Field(chosenTerrain, EFortPosition.NO_FORT, ETreasure.NO_TREASURE, EPlayerPosition.NO_PLAYER));
    			placedCount++; }
    		}
        }else if(chosenTerrain == EField.WATER) {
        	minFields=10;
		while (placedCount <= minFields) {
			int x = random.nextInt(rows);
			int y = random.nextInt(columns);

			Coordinate coord = new Coordinate(x, y);
			generatedHalfMap.put(coord,
					new Field(chosenTerrain, EFortPosition.NO_FORT, ETreasure.NO_TREASURE, EPlayerPosition.NO_PLAYER));
			placedCount++;
		}
       }
	}
	
	public boolean canPlaceMouintain(Coordinate coord) {
		List<Coordinate> neighbours = getNeighbors(coord);
		for(Coordinate cord: neighbours) {
			if(!validator.isWithinMapBounds(coord)) {
				neighbours.remove(cord);
			}
		}
		int count = 0;
		for(Coordinate cord : neighbours) {
		  EField currentField = generatedHalfMap.get(coord).getTerrain();
		  if(currentField == EField.GRASS) {
			  count++;
		  }
		}
		
		if(count>6) {
			return true;
		}
		return false;
	}
	

	    private List<Coordinate> getNeighbors(Coordinate coord) {
	        int x = coord.getX();
	        int y = coord.getY();
	        return List.of(
	                new Coordinate(x - 1, y), new Coordinate(x + 1, y),
	                new Coordinate(x, y - 1), new Coordinate(x, y + 1),
	                new Coordinate(x+1,y-1), new Coordinate (x-1,y-1),
	                new Coordinate(x-1,y+1), new Coordinate(x+1,y+1)
	        );
	    }
	    
	

	/*
	 * i am choosing a random grass field to put the fort on, if the field chosen is
	 * not grass, the function get's called again.
	 */
	public void setCastleOnGrassField() {
		int x = random.nextInt(rows);
		int y = random.nextInt(columns);
		Coordinate coord = new Coordinate(x, y);
		Field field = generatedHalfMap.get(coord);
		if (field.getTerrain() == EField.GRASS) {
			field.setFortPosition(EFortPosition.MY_FORT);
			field.setCastle();
		} else
			setCastleOnGrassField();
	}

	public void printMap() {
		for (int x = 0; x < rows; x++) {
			for (int y = 0; y < columns; y++) {
				Coordinate coord = new Coordinate(x, y);
				Field field = generatedHalfMap.get(coord);
				EField terrain = field.getTerrain();
				System.out.print(terrain + " ");
			}
			System.out.println();
			System.out.print("terrains " + this.fieldcount);
			System.out.print("terrains " + this.mouintaincount);
			System.out.print("terrains " + this.watercount);
		}
	}

}
