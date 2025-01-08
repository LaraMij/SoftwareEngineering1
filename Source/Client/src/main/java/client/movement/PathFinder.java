package client.movement;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.map.ClientMap;
import client.map.Coordinate;
import client.map.EField;
import client.map.Field;

import java.util.PriorityQueue;

public class PathFinder {

	private Logger logger = LoggerFactory.getLogger(PathFinder.class);
	
	public List<Coordinate> calculateShortestPath(ClientMap map, Coordinate start, Coordinate goal, Set<Coordinate>mapHalf, Set<Coordinate>visited) {
		Map<Coordinate,Coordinate> previousPaths = calculateShortestPathMap(map,start,goal,mapHalf,visited);
		LinkedList<Coordinate> orderedPathList = new LinkedList<>();
		Coordinate current = goal;

		while (current != null && !current.equals(start)) {
			orderedPathList.addFirst(current);
			current = previousPaths.get(current);
		}

		if (current == null) {
			return Collections.emptyList(); // No valid path found
		}

		return orderedPathList;
	}
	
	private Map<Coordinate, Coordinate> calculateShortestPathMap(ClientMap map, Coordinate start, Coordinate goal, Set<Coordinate>mapHalf, Set<Coordinate>visited) {
		Map<Coordinate, Integer> distances = new HashMap<>();
		Map<Coordinate, Coordinate> previousPaths = new HashMap<>();
		Set<Coordinate> settledPaths = new HashSet<>();
		PriorityQueue<Coordinate> unsettledPaths = new PriorityQueue<>(Comparator.comparingInt(distances::get));

		map.getClientMap().keySet().forEach(path -> distances.put(path, Integer.MAX_VALUE));
		distances.put(start, 0);
		unsettledPaths.add(start);

		while (!unsettledPaths.isEmpty()) {
			Coordinate currentPath = unsettledPaths.poll();
			if (currentPath.equals(goal)) {
				break;
			}
			settledPaths.add(currentPath);

			for (Map.Entry<Coordinate, EPlayerMove> neighborEntry : getNeighbors(map.getClientMap(), currentPath,
					mapHalf).entrySet()) {
				Coordinate neighbor = neighborEntry.getKey();
				if (!settledPaths.contains(neighbor)) {
					
					if(visited.contains(neighbor)) {
						map.getClientMap().get(neighbor).getTerrain().increaseWeight(30);
					} 
					int newDistance = distances.get(currentPath) + map.getClientMap().get(neighbor).getTerrain().getWeight();
					if (newDistance < distances.get(neighbor)) {
						distances.put(neighbor, newDistance);
						previousPaths.put(neighbor, currentPath);
						unsettledPaths.add(neighbor);
					}
				}
			}
		}

		return previousPaths;
	}
	
	//all neigbour stuff should also be in map model i think ? 
	private Map<Coordinate, EPlayerMove> getNeighbors(Map<Coordinate, Field> map, Coordinate coord, Set<Coordinate> mapHalf) {
		Map<Coordinate, EPlayerMove> neighbors = new HashMap<>();
	//	mapModel.setFullMap(mymap);
		EPlayerMove[] moves = { EPlayerMove.UP, EPlayerMove.DOWN, EPlayerMove.LEFT, EPlayerMove.RIGHT };
		Coordinate[] directions = { new Coordinate(-1, 0), // Up
				new Coordinate(1, 0), // Down
				new Coordinate(0, -1), // Left
				new Coordinate(0, 1) // Right
		};
		for(int i = 0; i < directions.length; i++) {
			Coordinate direction = directions[i];
			Coordinate neighbor = new Coordinate(coord.getX() + direction.getX(), coord.getY() + direction.getY());
			if(mapHalf.contains(neighbor) && map.get(neighbor).getTerrain() != EField.WATER) {
				neighbors.put(neighbor, moves[i]);
			}
		}

		if (neighbors.isEmpty()) {
			logger.error("issue in PathFinder getNeighbors, no neigbours found");
		}
		return neighbors;
	}
}