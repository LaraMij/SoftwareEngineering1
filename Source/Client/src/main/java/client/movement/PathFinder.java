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

	private final Logger logger = LoggerFactory.getLogger(PathFinder.class);
	
	//dijkstra algorithm was inspired by following tutorials:
	//https://github.com/geekific-official/geekific-youtube/blob/main/graph-theory/dijkstra/src/main/java/com/youtube/geekific/Dijkstra.java
	//https://www.geeksforgeeks.org/dijkstras-shortest-path-algorithm-in-java-using-priorityqueue/
		
		/*
		 * Citation of my first inspiration, in this case i used their copyright their posted directly in their github as a citation 
		 * links to the code is in comment above this one
		 * MIT License
		 *
		 * Copyright (c) 2024 Geekific (https://www.youtube.com/c/Geekific)
		 *
		 * Permission is hereby granted, free of charge, to any person obtaining a copy
		 * of this software and associated documentation files (the "Software"), to deal
		 * in the Software without restriction, including without limitation the rights
		 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
		 * copies of the Software, and to permit persons to whom the Software is
		 * furnished to do so, subject to the following conditions:
		 *
		 * The above copyright notice, Geekific's channel link and this permission notice
		 * shall be included in all copies or substantial portions of the Software.
		 *
		 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
		 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
		 * FITNESS FOR A PARTICULAR PURPOSE AND NON-INFRINGEMENT. IN NO EVENT SHALL THE
		 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
		 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
		 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
		 * SOFTWARE.
		 * 
		 * 
		 * second source for inspiration
		 * 
		 * 1. Source : Geeksforgeeks
		 * 2. Name : Dijkstra’s shortest path algorithm in Java using PriorityQueue
		 * 3. Source link : https://www.geeksforgeeks.org/dijkstras-shortest-path-algorithm-in-java-using-priorityqueue/
		 */
	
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
	
	private Map<Coordinate, EPlayerMove> getNeighbors(Map<Coordinate, Field> map, Coordinate coord, Set<Coordinate> mapHalf) {
		Map<Coordinate, EPlayerMove> neighbors = new HashMap<>();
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
			for(int i = 0; i < directions.length; i++) {
				Coordinate direction = directions[i];
				Coordinate neighbor = new Coordinate(coord.getX() + direction.getX(), coord.getY() + direction.getY());
				if(map.containsKey(neighbor) && map.get(neighbor).getTerrain() != EField.WATER) {
					neighbors.put(neighbor, moves[i]);
				}
			}
			logger.info("Currently in PathFinder getNeighbors and no neigbours were found");
		}
		return neighbors;
	}
}