package aiData;

import mapData.Field;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Random;

import mapData.ClientMap;
import mapData.Coordinate;
import mapData.EField;
import mapData.EPlayerPosition;

public class PathFinder {
	public PathFinder(ClientMap mymap) {
		super();
		this.mymap = mymap;
		this.copyOfClientMap = mymap.getClientMap();
		mymap.determineMyHalfOfFullMap(findMyPlayerPosition());
		this.myXbeginning = mymap.getMyHalfStartPointX();
		this.myXend = mymap.getMyHalfEndPointX();
		this.myYbeginning = mymap.getMyHalfStartPointY();
		this.myYend = mymap.getMyHalfEndPointY();
		this.enemyXend = mymap.getEnemyXend();
		this.enemyXstart = mymap.getEnemyXstart();
		this.enemyYend = mymap.getEnemyYend();
		this.enemyYstart = mymap.getEnemyYstart();
		System.out.println(
				"i am new path finder constructor and my enemies x and y are = " + enemyYend + " " + enemyYstart);
	}

	int myXbeginning = 0;
	int myXend = 0;
	int myYbeginning = 0;
	int myYend = 0;
	private int enemyYstart;
	private int enemyYend;
	private int enemyXstart;
	private int enemyXend;
	private EPlayerMove move;
	private ClientMap mymap;
	private Queue<EPlayerMove> moveQueue = new LinkedList<>();
	List<Coordinate> alreadyVisited = new ArrayList<>();
	private Map<Coordinate, Field> copyOfClientMap;

	public Map<Coordinate, Field> getCopyOfClientMap() {
		return copyOfClientMap;
	}

	public void setCopyOfClientMap(ClientMap clientMap) {
		this.copyOfClientMap = clientMap.getClientMap();
		System.out.println("i am new client map and my enemies x and y are = " + enemyYend + " " + enemyYstart);
	}

	Random random = new Random();
	private static Logger logger = LoggerFactory.getLogger(PathFinder.class);

	public void initializeMoves(List<EPlayerMove> moves) {
		moveQueue.clear();
		moveQueue.addAll(moves);
	}

	public Coordinate findMyPlayerPosition() {
		Coordinate coordOfMyPlayer = new Coordinate();
		for (Map.Entry<Coordinate, Field> entry : copyOfClientMap.entrySet()) {
			Coordinate coord = entry.getKey();
			Field field = entry.getValue();
			if (field.getPlayerPosition() == EPlayerPosition.BOTH_PLAYERS
					|| field.getPlayerPosition() == EPlayerPosition.MY_PLAYER) {
				coordOfMyPlayer = coord;
			}
		}

		return coordOfMyPlayer;
	}
	
	public Coordinate getGoal(ClientMap map,Set<Coordinate>visited, boolean tresureCollected) {
		Optional<Coordinate>coordinate = map.getTreasurePosition();
		if(coordinate.isPresent()) {
			return coordinate.get();
		}
		Optional<Coordinate>castleCoord = map.getEnemyCastlePosition();
		if(tresureCollected && castleCoord.isPresent()) {
			return castleCoord.get();
		}
		return getRandomUnvisitedGrass(visited,!tresureCollected);
		
	}

	public Coordinate getRandomUnvisitedGrass(Set<Coordinate> visited, boolean isMyHalf) {
		for (Map.Entry<Coordinate, Field> entry : copyOfClientMap.entrySet()) {
			Coordinate current = entry.getKey();
			Field field = entry.getValue();
			boolean isXCoordinateValid = false;
			boolean isYCoordinateValid = false;
			if (isMyHalf) {
				isXCoordinateValid = current.getX() >= this.myXbeginning && current.getX() <= this.myXend;
				isYCoordinateValid = current.getY() >= this.myYbeginning && current.getY() <= this.myYend;
			} else {
				isXCoordinateValid = current.getX() >= this.enemyXstart && current.getX() <= this.enemyXend;
				isYCoordinateValid = current.getY() >= this.enemyYstart && current.getY() <= this.enemyYend;
			}
			boolean isGrass = field.getTerrain() == EField.GRASS;
			boolean isAlreadyVisited = visited.contains(current);
			if (isXCoordinateValid && isYCoordinateValid && isGrass && !isAlreadyVisited) {
				return current;
			}

		}
		System.out.println("NO GOAL");

		throw new IllegalStateException("a goal wasn't found"); 

	}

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

	public List<EPlayerMove> reconstructPath(Map<Coordinate, Coordinate> previousPaths, Coordinate start,
			Coordinate goal) {
		List<EPlayerMove> moves = new LinkedList<>();
		Coordinate current = goal;

		while (!current.equals(start)) {
			Coordinate previous = previousPaths.get(current);
			if (previous == null) {
				return Collections.emptyList(); // No path found
			}
			moves.add(0, getMoveDirection(previous, current));
			current = previous;
		}

		return moves;
	}

	public Map<Coordinate, Coordinate> calculateShortestPath(Coordinate start, Coordinate goal, boolean isEnemy,Set<Coordinate>visited) {
		Map<Coordinate, Integer> distances = new HashMap<>();
		Map<Coordinate, Coordinate> previousPaths = new HashMap<>();
		Set<Coordinate> settledPaths = new HashSet<>();
		boolean isEnemyTeretory = isEnemy;
		PriorityQueue<Coordinate> unsettledPaths = new PriorityQueue<>(Comparator.comparingInt(distances::get));

		copyOfClientMap.keySet().forEach(path -> distances.put(path, Integer.MAX_VALUE));
		distances.put(start, 0);
		unsettledPaths.add(start);

		while (!unsettledPaths.isEmpty()) {
			Coordinate currentPath = unsettledPaths.poll();
			if (currentPath.equals(goal)) {
				break;
			}
			settledPaths.add(currentPath);

			for (Map.Entry<Coordinate, EPlayerMove> neighborEntry : getNeighbors(copyOfClientMap, currentPath,
					isEnemyTeretory).entrySet()) {
				Coordinate neighbor = neighborEntry.getKey();
				if (!settledPaths.contains(neighbor)) {
					
					if(visited.contains(neighbor)) {
						copyOfClientMap.get(neighbor).getTerrain().increaseWeight(30);
					} 
					int newDistance = distances.get(currentPath) + copyOfClientMap.get(neighbor).getTerrain().getWeight();
					if (newDistance < distances.get(neighbor)) {
						distances.put(neighbor, newDistance);
						previousPaths.put(neighbor, currentPath);
						unsettledPaths.add(neighbor);
					}
				}
			}
		}

		// return reconstructPath(previousPaths, start, goal);
		return previousPaths;
	}

	public List<Coordinate> convertPreviousPathsToOrderedList(Map<Coordinate, Coordinate> previousPaths,
			Coordinate start, Coordinate goal) {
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

	private Map<Coordinate, EPlayerMove> getNeighbors(Map<Coordinate, Field> map, Coordinate coord, boolean isEnemy) {
		Map<Coordinate, EPlayerMove> neighbors = new HashMap<>();
		EPlayerMove[] moves = { EPlayerMove.UP, EPlayerMove.DOWN, EPlayerMove.LEFT, EPlayerMove.RIGHT };
		Coordinate[] directions = { new Coordinate(-1, 0), // Up
				new Coordinate(1, 0), // Down
				new Coordinate(0, -1), // Left
				new Coordinate(0, 1) // Right
		};
		boolean isEnemyTeretory = isEnemy;
		if (isEnemyTeretory) {
			for (int i = 0; i < directions.length; i++) {
				Coordinate direction = directions[i];
				Coordinate neighbor = new Coordinate(coord.getX() + direction.getX(), coord.getY() + direction.getY());
				if (isWithinFullMapBounds(neighbor) && map.containsKey(neighbor)
						&& map.get(neighbor).getTerrain() != EField.WATER) {
					neighbors.put(neighbor, moves[i]);
				}
			}
		} else {
			for (int i = 0; i < directions.length; i++) {
				Coordinate direction = directions[i];
				Coordinate neighbor = new Coordinate(coord.getX() + direction.getX(), coord.getY() + direction.getY());
				if (isWithinBounds(neighbor) && map.containsKey(neighbor)
						&& map.get(neighbor).getTerrain() != EField.WATER) {
					neighbors.put(neighbor, moves[i]);
				}
			}
		}

		if (neighbors.isEmpty()) {
			logger.error("issue in PathFinder getNeighbors, no neigbours found");
		}
		return neighbors;
	}

	private boolean isWithinBounds(Coordinate coord) {

		return coord.getX() >= myXbeginning && coord.getX() <= myXend && coord.getY() >= myYbeginning
				&& coord.getY() <= myYend;
	}

	private boolean isWithinFullMapBounds(Coordinate coord) {
		int maxX = 0;
		int maxY = 0;
		if (this.enemyXend == 19 || this.myXend == 19) {
			maxX = 19;
			maxY = 4;
		} else {
			maxX = 9;
			maxY = 9;
		}

		return coord.getX() >= 0 && coord.getX() <= maxX && coord.getY() >= 0 && coord.getY() <= maxY;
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
		throw new IllegalArgumentException("Invalid move from " + from + " to " + to);
	}

	public void printMoves(List<EPlayerMove> moves) {
		String movesString = moves.stream().map(EPlayerMove::toString).collect(Collectors.joining(" -> "));
		System.out.println("Moves: " + movesString);
	}

}
