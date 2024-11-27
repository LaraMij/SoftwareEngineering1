package halfMapGeneration;

import mapData.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mapData.Coordinate;
import mapData.EField;

//TODO check for islands
//TODO check for correct number of fields
//TODO send it back to map generator if wrong
public class MapValidator {
    int minMouintains = 5;
    int minWater = 7;
    private static Logger logger = LoggerFactory.getLogger(MapValidator.class);

//needstobetested
    /*
public boolean checkIfCornersAreWalkable(Map<Coordinate,Field> mapToValidate) {
	int walkableFields=0;
	double walkability = 0;
	Map<Coordinate,Field> map = mapToValidate;
	List<Coordinate> edges = new ArrayList<>();
    int rows = 10;
    int columns = 5;
    
      //filling all the edges i have 
      for (int y = 0; y < 5; y++) {
          edges.add(new Coordinate(0, y));
      }

      for (int y = 0; y < 5; y++) {
          edges.add(new Coordinate(rows - 1, y));
      }

      for (int x = 0; x < rows; x++) {
          edges.add(new Coordinate(x, 0));
      }

      for (int x = 0; x < rows; x++) {
          edges.add(new Coordinate(x, columns - 1));
      }
      
      for (Coordinate currentCoordinate : edges) {
          Field currentField = map.get(currentCoordinate);
          
          if (currentField.getTerrain() == EField.GRASS || currentField.getTerrain() == EField.MOUNTAIN) {
              walkableFields++;
          }
      }
      
      //we check if at least 51% of the edges is walkable if not we return false
      int numberOfEdgeFields=edges.size();
      walkability = ((double)walkableFields/numberOfEdgeFields)*100;
      
      if(walkability < 51) {
    	  logger.trace("printed out false for walkability");
    	  return false;
      }
      logger.trace("printed out true for walkability");
      return true;
}*/

public boolean isEnoughWater(Map<Coordinate,Field> mapToValidate) {
	int countWater=0;
	
	for(Map.Entry<Coordinate,Field>oneValue : mapToValidate.entrySet()) {
		Field field = oneValue.getValue();
		if(field.getTerrain() == EField.WATER) {
			countWater++;
		}
	}
	
	if(countWater>=this.minWater) {
		logger.trace("printed out true for minWater");
		return true;
	}
	logger.trace("printed out false for minWater");
	return false;
}

public boolean isEnoughMouintains(Map<Coordinate,Field> mapToValidate) {
	int countMouintains=0;
	
	for(Map.Entry<Coordinate,Field>oneValue : mapToValidate.entrySet()) {
		Field field = oneValue.getValue();
		if(field.getTerrain() == EField.MOUNTAIN) {
			countMouintains++;
		}
	}
	
	if(countMouintains>=this.minMouintains) {
		logger.trace("printed out true for minMount");
		return true;
	}
	logger.trace("printed out false for minMount");
	return false;
} 
    
    public boolean checkIfCornersAreWalkable(Map<Coordinate, Field> mapToValidate) {
        Map<Coordinate, Field> map = mapToValidate;

        // these are fixed since i always send the same size halfmap
        int rows = 10; 
        int columns = 5; 

        // i guess it can't be more then 2 so i will keep track like this
        int leftEdgeWaterCount = 0;
        int rightEdgeWaterCount = 0;
        int topEdgeWaterCount = 0;
        int bottomEdgeWaterCount = 0;

        // left
        for (int y = 0; y < columns; y++) {
            Coordinate coord = new Coordinate(0, y);
            Field field = map.get(coord);
            if (field.getTerrain() == EField.WATER) {
                leftEdgeWaterCount++;
            }
        }

        // right
        for (int y = 0; y < columns; y++) {
            Coordinate coord = new Coordinate(rows - 1, y);
            Field field = map.get(coord);
            if (field.getTerrain() == EField.WATER) {
                rightEdgeWaterCount++;
            }
        }

        // up
        for (int x = 0; x < rows; x++) {
            Coordinate coord = new Coordinate(x, 0);
            Field field = map.get(coord);
            if (field.getTerrain() == EField.WATER) {
                topEdgeWaterCount++;
            }
        }

        // down
        for (int x = 0; x < rows; x++) {
            Coordinate coord = new Coordinate(x, columns - 1);
            Field field = map.get(coord);
            if (field.getTerrain() == EField.WATER) {
                bottomEdgeWaterCount++;
            }
        }

        
        if (leftEdgeWaterCount > 2) {
            logger.trace("Left edge has too much water: " + leftEdgeWaterCount);
            return false;
        }
        if (rightEdgeWaterCount > 2) {
            logger.trace("Right edge has too much water: " + rightEdgeWaterCount);
            return false;
        }
        if (topEdgeWaterCount > 2) {
            logger.trace("Top edge has too much water: " + topEdgeWaterCount);
            return false;
        }
        if (bottomEdgeWaterCount > 2) {
            logger.trace("Bottom edge has too much water: " + bottomEdgeWaterCount);
            return false;
        }

        logger.trace("All edges are walkable with acceptable water limits");
        return true;
    }
    


public Coordinate getFirstWalkableField(Map<Coordinate, Field> mapToValidate) {
	Coordinate start = null;
    for (Map.Entry<Coordinate, Field> entry : mapToValidate.entrySet()) {
        EField terrain = entry.getValue().getTerrain();
        if (terrain == EField.GRASS || terrain == EField.MOUNTAIN) {
            start = entry.getKey();
            break;
        }
    }
    
    if(start == null){
    	logger.error("no field that is walkable was found");
    }
    return start;
}    
    
public boolean isMapConnected(Map<Coordinate, Field> mapToValidate) {
    Coordinate start = getFirstWalkableField(mapToValidate);
    
    /*
    for (Map.Entry<Coordinate, Field> entry : mapToValidate.entrySet()) {
        EField terrain = entry.getValue().getTerrain();
        if (terrain == EField.GRASS || terrain == EField.MOUNTAIN) {
            start = entry.getKey();
            break;
        }
    } */


    //Use floodfill with BFS
    //source where i got the idea and used the code from to implement this method in my own project in link bellow: 
    //https://stackoverflow.com/questions/16380026/implementing-bfs-in-java
    //https://www.youtube.com/watch?v=mt0--BoHTLI&ab_channel=BrokeCoder
    
    
    Set<Coordinate> visited = new HashSet<>();
    Queue<Coordinate> queue = new LinkedList<>();
    queue.add(start);
    visited.add(start);

    while (!queue.isEmpty()) {
        Coordinate current = queue.poll();
        // Get all neighbors
        for (Coordinate neighbor : getNeighbors(current)) {
            Field neighborField = mapToValidate.get(neighbor);
            if (neighborField != null &&
                (neighborField.getTerrain() == EField.GRASS || neighborField.getTerrain() == EField.MOUNTAIN) &&
                !visited.contains(neighbor)) {
                
                visited.add(neighbor);
                queue.add(neighbor);
            }
        }
    }

    // here i am checking if all grass and mouintain fields were visited 
    for (Map.Entry<Coordinate, Field> entry : mapToValidate.entrySet()) {
        EField terrain = entry.getValue().getTerrain();
        if ((terrain == EField.GRASS || terrain == EField.MOUNTAIN) && !visited.contains(entry.getKey())) {
        	logger.info("island");
            return false; // There is a disconnected grass or mouintain tile
        }
    }
    logger.info("no island");
    return true; // All grass and mouintain tiles are connected
}


private List<Coordinate> getNeighbors(Coordinate coord) {
    int x = coord.getX();
    int y = coord.getY();

    List<Coordinate> validNeighbors = new ArrayList<>();

    
    Coordinate[] potentialNeighbors = new Coordinate[] {
            new Coordinate(x - 1, y), new Coordinate(x + 1, y),  // Left, Right
            new Coordinate(x, y - 1), new Coordinate(x, y + 1),  // Up, Down
    };

    
    for (Coordinate neighbor : potentialNeighbors) {
        if (isWithinMapBounds(neighbor)) {
            validNeighbors.add(neighbor);
        }
    }

    return validNeighbors;
}

// Method to check if a coordinate is within the map bounds
private boolean isWithinMapBounds(Coordinate coord) {
    int x = coord.getX();
    int y = coord.getY();

    // since i am only checking my own half map i know what dimensions it has to be
    int mapWidth = 10; 
    int mapHeight = 5; 

    return x >= 0 && x < mapWidth && y >= 0 && y < mapHeight;
}


}
