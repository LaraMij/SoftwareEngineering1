package client.movement;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import client.exceptions.move.GoalFinderIllegalStateException;
import client.halfMap.HalfMapGenerator;
import client.map.ClientMap;
import client.map.Coordinate;
import client.map.EField;
import client.map.EMapFormat;
import client.map.Field;
import client.models.GameProperties;
 
public class GoalFinder {
	

	public Coordinate getGoal(GameProperties gameProperties, Set<Coordinate> visited, Set<Coordinate> mapHalf) {

		Optional<Coordinate> priorityCoordinate = Optional.empty();
		if (gameProperties.isTreasureFound()) {
			priorityCoordinate = gameProperties.getCurrentMap().getEnemyCastlePosition();
		} else {
			priorityCoordinate = gameProperties.getCurrentMap().getTreasurePosition();
		}

		if (priorityCoordinate.isPresent()) {
			return priorityCoordinate.get();
		}

		return getNextGrassNeighbour(gameProperties, visited, mapHalf);
	}
	
	private Coordinate getNextGrassNeighbour(GameProperties gameProperties, Set<Coordinate> visited, Set<Coordinate> mapHalf) {
		
		List<Coordinate> neighbours = HalfMapGenerator.getNeighbors(gameProperties.getMyPlayerPosition(), true);
		for(Coordinate neighbour : neighbours) {
			boolean notVisited =  visited.stream().filter(c -> c.getX() == neighbour.getX() && c.getY() == neighbour.getY()).count() == 0;
		    boolean isValidCoord = mapHalf.contains(neighbour);
		    if(isValidCoord && notVisited ) {
			    boolean isGrassField = gameProperties.getCurrentMap().getClientMap().get(neighbour).getTerrain() == EField.GRASS;
			    if(isGrassField)
			    	return neighbour;
		    }
		}
		
		return getRandomUnvisitedGrass(gameProperties.getCurrentMap(), visited, mapHalf);
	}

	// first i look if the treasure is available or the enemy position (only if i
	// found treasure already) if neither of those are true and no direct neighbour is grass then
	// i look for a random unvisited grass field
	private Coordinate getRandomUnvisitedGrass(ClientMap map, Set<Coordinate> visited, Set<Coordinate> mapHalf) throws GoalFinderIllegalStateException {
		
		if(map.getColumns() == 0 || map.getRows() == 0) {
			throw new GoalFinderIllegalStateException("A goal wasn't found");
		}
		for (Map.Entry<Coordinate, Field> entry : map.getClientMap().entrySet()) {
			Coordinate current = entry.getKey();
			Field field = entry.getValue();
			boolean isTheCoordinateValid = mapHalf.contains(current);
			boolean isGrass = field.getTerrain() == EField.GRASS;
			boolean isAlreadyVisited = visited.contains(current);
			if (isTheCoordinateValid && isGrass && !isAlreadyVisited) {
				return current;
			}
		}

		throw new GoalFinderIllegalStateException("A goal wasn't found");

	}

	// not needed,from splitter send just the enemy half map , not responsibility of
	// this class
	public Coordinate getRandomBorderFieldInEnemyHalf(ClientMap map, EMapFormat format, int enemyStartX,
			int enemyStartY, int enemyEndX, int enemyEndY, boolean playerIsOnUpperSide) {
		switch (format) {
		case RECTANGLE:
			for (int y = 0; y < enemyEndY; y++) {
				Coordinate coordinate = new Coordinate(enemyStartX, y);
				Field field = map.getClientMap().get(coordinate);
				if (field.getTerrain() == EField.GRASS || field.getTerrain() == EField.MOUNTAIN) {
					return coordinate;
				}
			}
			break;
		case SQUARE:
			if (playerIsOnUpperSide) {
				for (int x = 0; x < enemyEndX; x++) {
					Coordinate coordinate = new Coordinate(x, enemyStartY);
					Field field = map.getClientMap().get(coordinate);
					if (field.getTerrain() == EField.GRASS || field.getTerrain() == EField.MOUNTAIN) {
						return coordinate;
					}
				}
			} else {
				for (int x = 0; x < enemyEndX; x++) {
					Coordinate coordinate = new Coordinate(x, enemyEndY);
					Field field = map.getClientMap().get(coordinate);
					if (field.getTerrain() == EField.GRASS || field.getTerrain() == EField.MOUNTAIN) {
						return coordinate;
					}
				}
			}
			break;
		default:
			break;
		}
		return null;
	}
}
