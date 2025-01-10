package client.halfMap;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.exceptions.ValidationException;
import client.map.Coordinate;
import client.map.EField;
import client.map.Field;
import client.notifications.Notification;

public class MapValidator { 
	private final int MIN_MOUNTAIN = 5;
	private final int MIN_WATER = 7;
	private final int MIN_GRASS = 25;
	private final int HALFMAP_WIDTH = 10;
	private final int HALFMAP_HEIGTH = 5;
	private static final Logger logger = LoggerFactory.getLogger(MapValidator.class);

	
	public Notification isMapValid(Map<Coordinate, Field> mapToValidate) {
		Notification notification = new Notification();

		try {
			checkTerrainAmount(mapToValidate, EField.WATER, MIN_WATER);
		}catch(ValidationException e) {
			logger.error("Not enough water fields");
			notification.addError("Not enough water fields", e);
		};
		
		try {
			checkTerrainAmount(mapToValidate, EField.MOUNTAIN, MIN_MOUNTAIN);
		}catch(ValidationException e) {
			logger.error("Not enough mouintain fields");
			notification.addError("Not enough mouintain fields", e);
		};
		
		try {
			checkTerrainAmount(mapToValidate, EField.GRASS, MIN_GRASS);
		}catch(ValidationException e) {
			logger.error("Not enough grass fields");
			notification.addError("Not enough grass fields", e);
		};
		
		try {
			checkIfCornersAreWalkable(mapToValidate);
		}catch(ValidationException e) {
			logger.error("Corners are not walkable");
			notification.addError("Corners are not walkable", e);
		};
		
		try {
			isMapConnected(mapToValidate);
		}catch(ValidationException e) {
			logger.error("Island found");
			notification.addError("Island found", e);
		};
		
		return notification;
	}

	// Method to check if a coordinate is within the map bounds
	public boolean isWithinMapBounds(Coordinate coord) {

		int x = coord.getX();
		int y = coord.getY();

		// since i am only checking my own half map i know what dimensions it has to be

		return x >= 0 && x < HALFMAP_WIDTH && y >= 0 && y < HALFMAP_HEIGTH;
	}

	private void checkTerrainAmount(Map<Coordinate, Field> mapToValidate, EField terrain, int minAmount) throws ValidationException {

		int countTerrain = 0;

		for (Map.Entry<Coordinate, Field> oneValue : mapToValidate.entrySet()) {
			Field field = oneValue.getValue();
			if (field.getTerrain() == terrain) {
				countTerrain++;
			}
		}

		if (countTerrain >= minAmount) {
			logger.trace("printed out true for " + terrain.name());
			return;
		}
		logger.trace("printed out false for " + terrain.name());
		throw new ValidationException("printed out false for " + terrain.name());
	}


	private void checkIfCornersAreWalkable(Map<Coordinate, Field> mapToValidate)throws ValidationException {

		Map<Coordinate, Field> map = mapToValidate;

		// these are fixed since i always send the same size halfmap
		int rows = HALFMAP_WIDTH;
		int columns = HALFMAP_HEIGTH;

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
			throw new ValidationException("Left edge has too much water: " + leftEdgeWaterCount);
		}
		if (rightEdgeWaterCount > 2) {
			logger.trace("Right edge has too much water: " + rightEdgeWaterCount);
			throw new ValidationException("Right edge has too much water: " + rightEdgeWaterCount);
		}
		if (topEdgeWaterCount > 2) {
			logger.trace("Top edge has too much water: " + topEdgeWaterCount);
			throw new ValidationException("Top edge has too much water: " + topEdgeWaterCount);
		}
		if (bottomEdgeWaterCount > 2) {
			logger.trace("Bottom edge has too much water: " + bottomEdgeWaterCount);
			throw new ValidationException("Bottom edge has too much water: " + bottomEdgeWaterCount);
		}

		logger.trace("All edges are walkable");
	}

	private Coordinate getFirstWalkableField(Map<Coordinate, Field> mapToValidate) {

		Coordinate start = null;

		for (Map.Entry<Coordinate, Field> entry : mapToValidate.entrySet()) {
			EField terrain = entry.getValue().getTerrain();
			if (terrain == EField.GRASS || terrain == EField.MOUNTAIN) {
				start = entry.getKey();
				break;
			}
		}

		if (start == null) {
			logger.error("no field that is walkable was found");
		}
		return start;
	}

	private void isMapConnected(Map<Coordinate, Field> mapToValidate) throws ValidationException {

		Coordinate start = getFirstWalkableField(mapToValidate);

		// Use floodfill with BFS
		// source where i got the idea and used the code from to implement this method
		// in my own project in link bellow:
		// https://stackoverflow.com/questions/16380026/implementing-bfs-in-java
		// https://www.youtube.com/watch?v=mt0--BoHTLI&ab_channel=BrokeCoder

		/*
		 * Inspiration for BFS algorithm was taken from 1. Source: Stack Overflow 2.
		 * Name : Implementing bfs in java 3. link to source :
		 * https://stackoverflow.com/questions/16380026/implementing-bfs-in-java
		 * 
		 * second source 1. Source : BrokeCoder 2. Name : Leetcode 733 - Flood Fill
		 * (using bfs) 3. link to source :
		 * https://www.youtube.com/watch?v=mt0--BoHTLI&ab_channel=BrokeCoder
		 * 
		 */

		Set<Coordinate> visited = new HashSet<>();
		Queue<Coordinate> queue = new LinkedList<>();
		queue.add(start);
		visited.add(start);

		while (!queue.isEmpty()) {
			Coordinate current = queue.poll();
			// Get all neighbors
			for (Coordinate neighbor : getNeighbors(current)) {
				Field neighborField = mapToValidate.get(neighbor);
				if (neighborField != null
						&& (neighborField.getTerrain() == EField.GRASS || neighborField.getTerrain() == EField.MOUNTAIN)
						&& !visited.contains(neighbor)) {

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

				throw new ValidationException("island was found in the map"); // There is a disconnected grass or mouintain tile
			}
		}
		logger.info("no island");

		 // All grass and mouintain tiles are connected
	}

	private List<Coordinate> getNeighbors(Coordinate coord) {

		int x = coord.getX();
		int y = coord.getY();

		List<Coordinate> validNeighbors = new ArrayList<>();

		Coordinate[] potentialNeighbors = new Coordinate[] { new Coordinate(x - 1, y), new Coordinate(x + 1, y), // Left,
				// Right
				new Coordinate(x, y - 1), new Coordinate(x, y + 1), // Up, Down
		};

		for (Coordinate neighbor : potentialNeighbors) {
			if (isWithinMapBounds(neighbor)) {
				validNeighbors.add(neighbor);
			}
		}

		return validNeighbors;
	}
}
