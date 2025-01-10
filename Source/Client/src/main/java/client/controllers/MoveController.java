package client.controllers;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.halfMap.HalfMapGenerator;
import client.map.Coordinate;
import client.map.EField;
import client.map.ETreasure;
import client.map.Field;
import client.map.MapSplitter;
import client.models.GameProperties;
import client.movement.EPlayerMove;
import client.movement.GoalFinder;
import client.movement.PathFinder;

public class MoveController {
	private final GoalFinder goalFinder;
	private final PathFinder pathFinder;
	private final Set<Coordinate> visited;
	private final MapSplitter splitter;
	private List<Coordinate> currentPath;
	private boolean pathToEnemyCalculated = false;
	
	private static Logger logger = LoggerFactory.getLogger(MoveController.class);
	
	public MoveController(GoalFinder goalFinder, PathFinder pathFinder) {
		this.goalFinder = goalFinder;
		this.pathFinder = pathFinder;
		this.visited = new HashSet<>();
		this.splitter = new MapSplitter();
		this.currentPath = new LinkedList<>();
	}
	
	public EPlayerMove nextMove(GameProperties gameProperty) {
		
		if(gameProperty.isTreasureFound() && !gameProperty.getEmptiedPathAfterTreasureFound()) {
			currentPath = new LinkedList<>();
			gameProperty.setEmptiedPathAfterTreasureFound(true);
		}
		 
		Coordinate myPosition = gameProperty.getMyPlayerPosition();
		EPlayerMove currentMove;
		visited.add(myPosition);
		Field field = gameProperty.getCurrentMap().getClientMap().get(myPosition);
		
		if(field.getTerrain() == EField.MOUNTAIN) {
			visitMouintainNeigbours(gameProperty,myPosition);
			
			boolean isTreasureSeen = gameProperty.getCurrentMap().getTreasurePosition().isPresent() && !gameProperty.isTreasureFound();
			boolean isEnemyCastleSeen = gameProperty.getCurrentMap().getEnemyCastlePosition().isPresent() && gameProperty.isTreasureFound();
			boolean isgoalSeen = !currentPath.isEmpty() && visited.contains(currentPath.getLast());
		
			if(isTreasureSeen || isEnemyCastleSeen || isgoalSeen) {
				currentPath = new LinkedList<>();
			}
		}
		
		if(!pathToEnemyCalculated && gameProperty.isTreasureFound() &&
				splitter.isWithinMyMapHalfBounds(gameProperty.getMyPlayerPosition())) {
			calculatePathToEnemyMap(gameProperty);
		} else if(
				(currentPath.isEmpty() && !gameProperty.isTreasureFound() && !pathToEnemyCalculated) ||
				(currentPath.isEmpty() && gameProperty.isTreasureFound() && pathToEnemyCalculated)) {
			logger.info("current path list is empty");
			calculateNewPath(gameProperty);
		} 
		
		/**
		 * treasure not found -- > look my half
		 * treasure found & not in enemy half --> find path to enemy
		 * treasure found & in enemy half --> find castle 
		 */
		
	    Coordinate nextCoordinate = currentPath.get(0);
	    
	    if(myPosition.equals(nextCoordinate)) {
	    	currentPath.remove(0);
	    	if(currentPath.isEmpty()) {
                calculateNewPath(gameProperty);
	    	}
	    	nextCoordinate = currentPath.get(0);	
	    }
	    
	    currentMove = getMoveDirection(myPosition, nextCoordinate);	
	    
	    logger.info("current move is before sending " + currentMove + " the coordinate for the goal is " + nextCoordinate 
	    		+" and	I am at " + myPosition  );
	    return currentMove;
	}
	
	private void calculatePathToEnemyMap(GameProperties gameProperty) {
		try {
			Coordinate enemyBorderCoordinate = goalFinder.getRandomBorderFieldInEnemyHalf(
					gameProperty.getCurrentMap(),
					splitter.getFormat(gameProperty.getCurrentMap()),
					splitter.getENEMY_MAP_START_X(),
					splitter.getENEMY_MAP_START_Y(),
					splitter.getENEMY_MAP_END_X(),
					splitter.getENEMY_MAP_END_Y(),
					splitter.isPlayerIsOnUpperSide()
					);
			Coordinate start = gameProperty.getMyPlayerPosition();
			Set<Coordinate> mapHalf = splitter.getHalf(gameProperty, gameProperty.isTreasureFound(), pathToEnemyCalculated);
			currentPath = pathFinder.calculateShortestPath(gameProperty.getCurrentMap(), start, enemyBorderCoordinate, 
					mapHalf, visited);
			
			pathToEnemyCalculated = true;
			
		} catch (Exception e) {
			e.printStackTrace();
			pathToEnemyCalculated = false;
		}
		
	}
	
	private void calculateNewPath(GameProperties gameProperty) {
		Coordinate myPosition = gameProperty.getMyPlayerPosition();
		Set<Coordinate>mapHalfCoordinates = splitter.getHalf(gameProperty, gameProperty.isTreasureFound(), pathToEnemyCalculated);
		Coordinate goal = goalFinder.getGoal(gameProperty, visited, mapHalfCoordinates);
		System.out.println(myPosition+ " " + goal +" "+ gameProperty.isTreasureFound());
		currentPath = pathFinder.calculateShortestPath(gameProperty.getCurrentMap(), myPosition, goal, mapHalfCoordinates, visited);
		logger.info("my position = "+myPosition + " currentPath index 0 = " + currentPath.get(0));
	}
	
	
	private EPlayerMove getMoveDirection(Coordinate from, Coordinate to) {
		int dx = to.getX() - from.getX();
		int dy = to.getY() - from.getY();

		if (dx == 1 && dy == 0) {
			return EPlayerMove.RIGHT;
		} else if (dx == -1 && dy == 0) {
			return EPlayerMove.LEFT;
		} else if (dx == 0 && dy == 1) {
			return EPlayerMove.DOWN;
		} else if (dx == 0 && dy == -1) {
			return EPlayerMove.UP;
		}
		throw new IllegalArgumentException("Invalid move from " + from.toString() + " to " + to.toString());
	}
	
	private void visitMouintainNeigbours(GameProperties gameProperty, Coordinate myPosition) {
		List<Coordinate> neighbours = HalfMapGenerator.getNeighbors(myPosition, false);
		for(Coordinate neighbour : neighbours) {
			if(gameProperty.getCurrentMap().isCoordinateInMapBorders(neighbour)) {
				Field neigbourField = gameProperty.getCurrentMap().getClientMap().get(neighbour);
				if(neigbourField.getTreasureState() == ETreasure.NO_TREASURE && !neigbourField.isEnemyCastleHere() && neigbourField.getTerrain() == EField.GRASS) {
					visited.add(neighbour);
				}
			}
		}
	}
}


