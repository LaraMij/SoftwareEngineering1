package client.movement;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import client.map.ClientMap;
import client.map.Coordinate;
import client.map.EField;
import client.map.EMapFormat;
import client.map.Field;
import client.models.GameProperties;
import messagesbase.messagesfromclient.ETerrain;

public class GoalFinder {
	//berge als visited markiert , abrech bedinungen wenn wir schatz gefunden haben zu enemy seite zu gehen, wenn 
	//werend der suche nach schatz oder gegnerischen burg wenn er visible ist abrechen und das ist neue goal 
	// get best goal function return optional coordinate 
	public Coordinate getGoal(GameProperties gameProperties, Set<Coordinate> visited, Set<Coordinate>mapHalf) {

	    Optional<Coordinate> priorityCoordinate = Optional.empty();		
	    if(gameProperties.isTreasureFound()) {
	    	priorityCoordinate = gameProperties.getCurrentMap().getEnemyCastlePosition();
		} else {
		    priorityCoordinate = gameProperties.getCurrentMap().getTreasurePosition();
		}
	    
	    if(priorityCoordinate.isPresent()) {
	    	return priorityCoordinate.get();
	    }
	    
	    return getRandomUnvisitedGrass(gameProperties.getCurrentMap(), visited, mapHalf);
	}
	
	public Coordinate getRandomUnvisitedGrass(ClientMap map, Set<Coordinate> visited, Set<Coordinate>mapHalf) {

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
		System.out.println("NO GOAL");

		throw new IllegalStateException("a goal wasn't found"); 

	}
	
		public Coordinate getRandomBorderFieldInEnemyHalf(ClientMap map, EMapFormat format, 
				int enemyStartX, int enemyStartY, int enemyEndX, int enemyEndY, boolean playerIsOnUpperSide) {
			switch(format) {
			case RECTANGLE:
				for(int y = 0; y < enemyEndY; y++) {
					Coordinate coordinate = new Coordinate(enemyStartX, y);
					Field field = map.getClientMap().get(coordinate);
					if(field.getTerrain() == EField.GRASS || field.getTerrain() == EField.MOUNTAIN) {
						return coordinate;
					}
				}
				break;
			case SQUARE:
					if(playerIsOnUpperSide) {
						for(int x = 0; x < enemyEndX; x++) {
							Coordinate coordinate = new Coordinate(x, enemyStartY);
							Field field = map.getClientMap().get(coordinate);
							if(field.getTerrain() == EField.GRASS || field.getTerrain() == EField.MOUNTAIN) {
								return coordinate;
							}
						}
					} else {
						for(int x = 0; x < enemyEndX; x++) {
							Coordinate coordinate = new Coordinate(x, enemyEndY);
							Field field = map.getClientMap().get(coordinate);
							if(field.getTerrain() == EField.GRASS || field.getTerrain() == EField.MOUNTAIN) {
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
