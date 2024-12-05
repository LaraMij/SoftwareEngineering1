package controllerData;


import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import java.util.Optional;

import aiData.CoordinateHelper;
import aiData.EPlayerMove;
import aiData.PathFinder;
import mapData.ClientMap;
import mapData.Coordinate;
import mapData.EField;
import messagesbase.messagesfromclient.PlayerRegistration;
import messagesbase.messagesfromserver.GameState;
import modelData.GameProperties;
import networkData.NetworkConverter;
import playerData.EPlayerState;
import playerData.Player;

public class GameController {

	private NetworkController network;
	private Player player = new Player("Lara", "Mijanovic", "laram88");
	private NetworkConverter converter = new NetworkConverter();
	//private boolean sentHalfMap = false;
	private boolean treasureFound = false;
	private boolean canCrossToEnemy = false;
	//private boolean enemyFortFound = false;
	private PathFinder pf;
	private GameProperties gp;
	int counterOfMoves = 0;

	public GameController(String gameMode, String baseUrl, String gameId, GameProperties gp) {
		network = new NetworkController(baseUrl, gameId);
		this.gp = gp;

	}

	private Queue<EPlayerMove> moveQueue = new LinkedList<>();
	Set<Coordinate> visited = new HashSet<>();

	public void initializeMoves(List<EPlayerMove> moves) {
		moveQueue.clear();
		moveQueue.addAll(moves);
	}

	public void registerPlayer() {
		network.playerRegistration(
				new PlayerRegistration(player.getFirstName(), player.getLastName(), player.getUaccount()));
		// String playerId = network.playerRegistration(new PlayerRegistration( "Lara",
		// "Mijanovic", "laram88"));
		// player.setPlayerID(playerId);

		try {
			gameUpdateToSendMap();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void gameUpdateToSendMap() throws InterruptedException {

		this.updateGameProperties();
		EPlayerState state = gp.getCurrentPlayerState();
		System.out.println(state);
		if (state == EPlayerState.WAIT) {
			try {
				Thread.sleep(2000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			gameUpdateToSendMap();
		}
		if (state == EPlayerState.ACT) {
			sendHalfMapToNetwork();
		}
	}

	public void waitForMyTurn() {
		this.updateGameProperties();
		EPlayerState state = gp.getCurrentPlayerState();
		while (state == EPlayerState.WAIT) {
			try {
				Thread.sleep(100);
				updateGameProperties();
				state = gp.getCurrentPlayerState();
				System.out.println("waiting");
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}

	public void sendHalfMapToNetwork() throws InterruptedException {
		network.sendHalfMap();
	}

	public ClientMap fillMyMapWithServerMap() {
		GameState state = network.getGameState();
		ClientMap map = converter.convertGameMap(state);
		gp.setCurrentMap(map);
		return map;

	}

	public void makeMove(List<Coordinate> helperListOfCoord, boolean checkForTreasure) {
		
		List<Coordinate> helperListOfCoordinates = helperListOfCoord;

		ClientMap map = gp.getCurrentMap();

		Coordinate myLocation = map.myPosition();
		if (isGameOver()) {
			System.exit(0);
		}
		while (!moveQueue.isEmpty() && !helperListOfCoordinates.isEmpty()
				&& (!gp.isTreasureFound() || !checkForTreasure)) {
			EPlayerMove nextMove = moveQueue.peek();
			System.out.println(nextMove.toString());
			while (!helperListOfCoordinates.get(0).equals(myLocation)) {
				Optional<Coordinate> coordTreasure = map.getTreasurePosition();
				int lastIndex = helperListOfCoordinates.size()-1;
				if(coordTreasure.isPresent() && !helperListOfCoordinates.get(lastIndex).equals(coordTreasure.get())) {
					return;
				}
				Optional<Coordinate> coordECastle = map.getEnemyCastlePosition();
				if(coordECastle.isPresent() && !helperListOfCoordinates.get(lastIndex).equals(coordECastle.get()) && !checkForTreasure) {
					return;
				}
				System.out.println(helperListOfCoordinates.get(0).getCoordinatesToString());
				System.out.println(myLocation.getCoordinatesToString());

				counterOfMoves++;
				System.out.println("this is my "+counterOfMoves + " move");
				
				network.sendMove(nextMove);
				this.updateGameProperties();
				map = gp.getCurrentMap();
				myLocation = map.myPosition();
				
				CoordinateHelper coordHelper = new CoordinateHelper();
				if(map.getClientMap().get(myLocation).getTerrain().equals(EField.MOUNTAIN)) {
					List<Coordinate>myNeighbours = coordHelper.getNeighbors(myLocation);
					for (int i = 0; i < myNeighbours.size(); i++) {
						Coordinate current = myNeighbours.get(i);
						visited.add(current);
					}
				}
				visited.add(myLocation);

				waitForMyTurn();
				if (isGameOver()) {
					System.exit(0);
				}
			}
			helperListOfCoordinates.remove(0);
			moveQueue.poll();
		}
	}

	public void playGame() {
		registerPlayer();

		if (isGameOver()) {
			System.exit(0);
		}

		findMyTreasure();
		if (isGameOver()) {
			System.exit(0);
		}

		this.canCrossToEnemy = true;
		System.out.print("i can cross " + canCrossToEnemy);
		findEnemyCastle();
	}

	public boolean isGameOver() {

		EPlayerState state = gp.getCurrentPlayerState();
		if (state == EPlayerState.WON) {
			gp.setGameDone(true);
			System.out.print("I won");
			return true;
		}
		if (state == EPlayerState.LOST) {
			gp.setGameDone(true);
			System.out.print("I lost");
			return true;
		}

		gp.setGameDone(false);
		return false;
	}

	public void updateGameProperties() {
		GameProperties newProperty = network.getNewGameProperties();
		gp.updateProperties(newProperty);
		
	}

	public void findMyTreasure() {
		int count = 0;
		CoordinateHelper coordHelper = new CoordinateHelper();
		updateGameProperties();

		waitForMyTurn();
		if (isGameOver()) {
			gp.setGameDone(isGameOver());
			System.exit(0);
		}
		while (!gp.isTreasureFound()) {
			ClientMap map = gp.getCurrentMap();
			pf = new PathFinder(map);
			Coordinate start = pf.findMyPlayerPosition();
			visited.add(start);
			if(map.getClientMap().get(start).getTerrain().equals(EField.MOUNTAIN)) {
				List<Coordinate>myNeighbours = coordHelper.getNeighbors(start);
				for (int i = 0; i < myNeighbours.size(); i++) {
					Coordinate current = myNeighbours.get(i);
					visited.add(current);
				}
			}
			//Coordinate goal = pf.getRandomUnvisitedGrass(visited, true);
			Coordinate goal = pf.getGoal(map, visited, gp.isTreasureFound());
			Map<Coordinate, Coordinate> listOfCoordinates = pf.calculateShortestPath(start, goal, canCrossToEnemy,visited);
			List<EPlayerMove> listOfMoves = pf.reconstructPath(listOfCoordinates, start, goal);
			List<Coordinate> helperListOfCoord = pf.convertPreviousPathsToOrderedList(listOfCoordinates, start, goal);
			if (listOfMoves.isEmpty()) {

				System.out.println("I AM EMPTY");
			}
			pf.printMoves(listOfMoves);
			initializeMoves(listOfMoves);
			/*
			 * for (EPlayerMove move : moveQueue) { System.out.println(move); }
			 */
			/*
			for (int i = 0; i < helperListOfCoord.size(); i++) {

				Coordinate current = helperListOfCoord.get(i);
				EField currentField = map.getClientMap().get(current).getTerrain();
				if(currentField==EField.MOUNTAIN) {
					
				}
				visited.add(current);
				System.out.print(" " + count++ + ". " + current.getCoordinatesToString());
			} */
			makeMove(helperListOfCoord, true);
			
			/*
			int secondCounter = 0;
			for(Coordinate coord : visited) {
				System.out.println(secondCounter++ +" "+coord.getCoordinatesToString());
			} */
			System.out.println("size of my visited list at the start of looking for my treasure is " + visited.size());
			this.updateGameProperties();

			System.out.println("/");
			System.out.println("I found the trasure, that is: " + treasureFound);
		}

	}

	public void findEnemyCastle() {
		int count = 0;
        CoordinateHelper coordHelper = new CoordinateHelper();
		waitForMyTurn();
		if (isGameOver()) {

			System.exit(0);
		}
		//Set<Coordinate> visitedByMe = new HashSet<>();
		System.out.println("size of my visited list at the start of looking for my enemy is " + visited.size());
		while (!this.isGameOver()) {
			ClientMap map = gp.getCurrentMap();
			pf.setCopyOfClientMap(map);
			Coordinate start = pf.findMyPlayerPosition();
			visited.add(start);
			if(map.getClientMap().get(start).getTerrain().equals(EField.MOUNTAIN)) {
				List<Coordinate>myNeighbours = coordHelper.getNeighbors(start);
				for (int i = 0; i < myNeighbours.size(); i++) {
					Coordinate current = myNeighbours.get(i);
					visited.add(current);
				}
			}
			//Coordinate goal = pf.getRandomUnvisitedGrass(visited, false);
			Coordinate goal = pf.getGoal(map, visited, true);
			Map<Coordinate, Coordinate> listOfCoordinates = pf.calculateShortestPath(start, goal, canCrossToEnemy,visited);
			List<EPlayerMove> listOfMoves = pf.reconstructPath(listOfCoordinates, start, goal);
			List<Coordinate> helperListOfCoord = pf.convertPreviousPathsToOrderedList(listOfCoordinates, start, goal);
			
			if (listOfMoves.isEmpty()) {
				System.out.println("I AM EMPTY");
			}
			
			pf.printMoves(listOfMoves);
			initializeMoves(listOfMoves);
			/*
			for (int i = 0; i < helperListOfCoord.size(); i++) {

				Coordinate current = helperListOfCoord.get(i);
				visited.add(current);
				System.out.print(" " + count++ + ". " + current.getCoordinatesToString());
			}*/
			
			makeMove(helperListOfCoord, false);
			System.out.println("size of my visited list at the start of looking for my enemy is " + visited.size());
			/*
			int secondCounter = 0;
			for(Coordinate coord : visited) {
				System.out.println(secondCounter++ +" "+coord.getCoordinatesToString());
			} */

		}
	}
}

