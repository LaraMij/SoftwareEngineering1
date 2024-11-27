package halfMapGeneration;

import mapData.Field;
import mapData.ClientMap;

import java.util.HashMap;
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
	private int totalCells = rows*columns;
	private double minWaterPrecentage = 0.14;
	private double minMountainPrecentage = 0.10;
	static int watercount=0;
	static int mouintaincount=0;
	static int fieldcount=0;
	private MapValidator validator = new MapValidator();
	private final int minMountains =  (int)Math.round((totalCells*minMountainPrecentage));
	private final int minWater =  (int)Math.round((totalCells*minWaterPrecentage));
    public Map<Coordinate,Field>generatedHalfMap= new HashMap<>();
    private Random random = new Random();
    private static Logger logger = LoggerFactory.getLogger(HalfMapGenerator.class);  
    
    public void generateHalfMap() {
    	mapWithOnlyGrassFields();
    	addOtherFieldsToMap(EField.MOUNTAIN, minMountains);
    	addOtherFieldsToMap(EField.WATER,minWater);
    	setCastleOnGrassField();
    	boolean isMapValid = validator.checkIfCornersAreWalkable(generatedHalfMap);
    	boolean isEnoughWater = validator.isEnoughWater(generatedHalfMap);
    	boolean isEnoughMount = validator.isEnoughMouintains(generatedHalfMap);
    	boolean isIslandPresent = validator.isMapConnected(generatedHalfMap);
    	if(!isMapValid || !isEnoughMount || !isEnoughWater || !isIslandPresent) {
    		generateHalfMap();
    	}
    	
      //  printMap();
        
     //   return generatedHalfMap;
    }
    
    /*
     * the idea is to create a map with only grass fields first and then add the other fields into the map
     * */
    public void mapWithOnlyGrassFields() {
    	for(int myRows=0; myRows<rows;myRows++) {
    		for(int myColumns=0;myColumns<columns;myColumns++) {
    			Coordinate cord= new Coordinate(myRows,myColumns);
    			//Field(ETerrain terrain, EFortPosition fortPosition, ETreasureState treasureState, EPlayerPosition playerPosition)
    			Field field = new Field(EField.GRASS,EFortPosition.NO_FORT,ETreasure.NO_TREASURE,EPlayerPosition.NO_PLAYER);
    			generatedHalfMap.put(cord,field);
    			fieldcount++;
    		}
    	}
    	logger.trace("all fields" + fieldcount);
    }
    
    /*
     * here i am checking if the field is mouintan or water, if it is mouintain it can be placed without an issue as long as the
     * minimum requeriment is filled out. but if we have a water field the logic of if it can be saved or not is handeled through the 
     * canPlaceTerrain function
     * */
    public void addOtherFieldsToMap(EField chosenTerrain, int minRequeriedFields) {
    	int placedCount = 0;
    	//it keeps  generating cards with wrong amount of water and mouintain fields so i am trying to go around it a bit
    	int minFields= minRequeriedFields + 1;
        while (placedCount <= minFields) {
            int x = random.nextInt(rows);
            int y = random.nextInt(columns);
            Coordinate coord = new Coordinate(x, y);
            generatedHalfMap.put(coord, new Field(chosenTerrain, EFortPosition.NO_FORT,ETreasure.NO_TREASURE,EPlayerPosition.NO_PLAYER));
            placedCount++; }
            /*
            if(chosenTerrain==EField.MOUNTAIN) {
            	generatedHalfMap.put(coord, new Field(chosenTerrain, EFortPosition.NO_FORT,ETreasure.NO_TREASURE,EPlayerPosition.NO_PLAYER));
                placedCount++;
                mouintaincount++;
            }
            else if (canPlaceTerrain(coord, chosenTerrain)) {
            	generatedHalfMap.put(coord, new Field(chosenTerrain, EFortPosition.NO_FORT,ETreasure.NO_TREASURE,EPlayerPosition.NO_PLAYER));
                placedCount++;
                watercount++;
            }
        } */
    }
    
    
    /*
     * here i am checking if the field is grass again if it is then we automatically return false, since that shouldn't happen at all
     * then i check my neighboring fields, if i have 2 or more grass or mouintan fields as neighbors then i can place a water field
     * since that won't result in creating an island, if not i return false. 
     */
     //this didn't always work so i made an island checker with BFS instead and i decided to recreate maps if they have islands instead
    public boolean canPlaceTerrain(Coordinate coordinate, EField chosenTerrain) {
        Field currentField = generatedHalfMap.get(coordinate);
        if (currentField.getTerrain() != EField.GRASS) {
            return false;
        }

        // Count adjacent GRASS and MOUNTAIN fields
        int accessibleNeighborCount = 0;
        for (Coordinate neighbor : getNeighbors(coordinate)) {
            Field neighborField = generatedHalfMap.get(neighbor);
            if (neighborField != null &&
                (neighborField.getTerrain() == EField.GRASS || neighborField.getTerrain() == EField.MOUNTAIN)) {
                accessibleNeighborCount++;
            }
        }
        if(chosenTerrain==EField.WATER && (accessibleNeighborCount<1)) return false;
        else return true;
    }
    
    /*
     * i am choosing a random grass field to put the fort on, 
     * if the field chosen is not grass, 
     * the function get's called again.
     * */
    public void setCastleOnGrassField() {
        int x = random.nextInt(rows);
        int y = random.nextInt(columns);
        Coordinate coord = new Coordinate(x,y);
        Field field = generatedHalfMap.get(coord);
        if(field.getTerrain() == EField.GRASS) {
        	field.setFortPosition(EFortPosition.MY_FORT);
        	field.setCastle();
        }else setCastleOnGrassField();
    }
    
    private Coordinate[] getNeighbors(Coordinate coord) {
        int x = coord.getX();
        int y = coord.getY();      
        
        return new Coordinate[]{
                new Coordinate(x - 1, y), new Coordinate(x + 1, y),
                new Coordinate(x, y - 1), new Coordinate(x, y + 1),
                new Coordinate(x+1,y-1), new Coordinate (x-1,y-1),
                new Coordinate(x-1,y+1), new Coordinate(x+1,y+1)
        };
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
            System.out.print("terrains "+this.fieldcount);
            System.out.print("terrains "+this.mouintaincount);
            System.out.print("terrains "+this.watercount);
        }
    }
    
    

}
