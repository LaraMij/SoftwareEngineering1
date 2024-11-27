package controllerData;


import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import aiData.EPlayerMove;
import aiData.PathFinder;
import halfMapGeneration.HalfMapGenerator;
import mapData.ClientMap;
import mapData.Coordinate;
import messagesbase.messagesfromclient.EMove;
import messagesbase.messagesfromclient.PlayerMove;
import messagesbase.messagesfromclient.PlayerRegistration;
import messagesbase.messagesfromserver.EPlayerGameState;
import messagesbase.messagesfromserver.GameState;
import networkData.NetworkConverter;
import playerData.EPlayerState;
import playerData.Player;

public class GameController {

	private NetworkController network;
	private Player player = new Player("Lara","Mijanovic","laram88");
	private NetworkConverter converter= new NetworkConverter();
	private boolean sentHalfMap = false;
	private boolean treasureFound = false;
	private PathFinder pf;

	
	public GameController(String gameMode, String baseUrl, String gameId) {
		network = new NetworkController(baseUrl, gameId);
		
		}
	
	
	private Queue<EPlayerMove> moveQueue = new LinkedList<>();
	public void initializeMoves(List<EPlayerMove> moves) {
	    moveQueue.clear();
	    moveQueue.addAll(moves);
	}
	
	public void registerPlayer() {
		String playerId = network.playerRegistration(new PlayerRegistration(player.getFirstName(),player.getLastName(),player.getUaccount()));
		//String playerId = network.playerRegistration(new PlayerRegistration( "Lara", "Mijanovic", "laram88"));
		player.setPlayerID(playerId);
				
				try {
					gameUpdateToSendMap();
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
	
	public void gameUpdateToSendMap() throws InterruptedException {
		EPlayerState state = network.getGameUpdate(player.getPlayerID());
		System.out.println(state);
		if(state==EPlayerState.WAIT){
			try {
				Thread.sleep(2000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} gameUpdateToSendMap();
		}
		if(state==EPlayerState.ACT) {
			sendHalfMapToNetwork();
		}	
	}
	
	//dodaj nesto za won i lost da prestane igra idk 
	public void waitForMyTurn() {
		EPlayerState state = network.getGameUpdate(player.getPlayerID());
        while(state==EPlayerState.WAIT) {
			try {
				Thread.sleep(200);
				state = network.getGameUpdate(player.getPlayerID());
				System.out.println("cekam");
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
        }
	}
	
	
	public void sendHalfMapToNetwork() throws InterruptedException {
		network.sendHalfMap(player.getPlayerID());
	}
	
	public ClientMap fillMyMapWithServerMap() {
		GameState state = network.getGameState(player.getPlayerID());
		ClientMap map = converter.convertGameMap(state);
		return map;
		//Map<Coordinate,Field>mapFromServer=converter.ConvertGameMap(state);
		//ClientMap myMap = new Map(mapFromServer);
	}
	
    public void makeMoveIfMyTurn(List<Coordinate> helperListOfCoord) {
    	List<Coordinate> helperListOfCoordinates = helperListOfCoord;
		GameState state = network.getGameState(player.getPlayerID());
		ClientMap map = converter.convertGameMap(state);
		Coordinate myLocation = map.myPosition();
        while(!moveQueue.isEmpty() && !helperListOfCoordinates.isEmpty()) {
        	EPlayerMove nextMove = moveQueue.peek();
        	System.out.println(nextMove.toString());
        	while(!helperListOfCoordinates.get(0).equals(myLocation)) {
        	System.out.println(helperListOfCoordinates.get(0).getCoordinatesToString());
        	System.out.println(myLocation.getCoordinatesToString());
            EMove serverMove = converter.convertToServerMove(nextMove);
            network.sendMove(PlayerMove.of(player.getPlayerID(),serverMove));
            state = network.getGameState(player.getPlayerID());
            map = converter.convertGameMap(state);
            myLocation = map.myPosition();
            waitForMyTurn();
            }
        	helperListOfCoordinates.remove(0);
        	moveQueue.poll();
        }
    }
	
	public void playGame() {
		registerPlayer();
		
		//pf.findMyPlayerPosition();
		//EPlayerMove move = pf.getNextMove();
        findMyTreasure();
		
		//EMove serverMove = converter.convertToServerMove(move);
		//network.sendMove(PlayerMove.of(player.getPlayerID(),serverMove));
		
	}
	
	public void findMyTreasure() {
		GameState gameState = network.getGameState(player.getPlayerID());
		boolean treasureFound = converter.isTreasureFound(gameState, player.getPlayerID());
		waitForMyTurn();
		while(!treasureFound) {	
			ClientMap map = fillMyMapWithServerMap();
			pf = new PathFinder(map);
			List<Coordinate> visited = new ArrayList<>();
			Coordinate start = pf.findMyPlayerPosition();
			visited.add(pf.findMyPlayerPosition());
			Coordinate goal = pf.randomCoordinateInMyHalf(visited);
			Map<Coordinate,Coordinate> listOfCoordinates = pf.calculateShortestPath(start,goal);
			List<EPlayerMove> listOfMoves = pf.reconstructPath(listOfCoordinates, start, goal);
			List<Coordinate> helperListOfCoord = pf.convertPreviousPathsToOrderedList(listOfCoordinates, start, goal);
			while(listOfMoves.isEmpty()) {
				//ako sam prazan isprintaj sve
				System.out.println("I AM EMPTY");
				map = fillMyMapWithServerMap();
				pf = new PathFinder(map);
			    start = pf.findMyPlayerPosition();
				visited.add(pf.findMyPlayerPosition());
				goal = pf.randomCoordinateInMyHalf(visited);
				listOfCoordinates = pf.calculateShortestPath(start, goal);
				listOfMoves = pf.reconstructPath(listOfCoordinates, start, goal);
			}
			pf.printMoves(listOfMoves);
			initializeMoves(listOfMoves);
			/*for (EPlayerMove move : moveQueue) {
			    System.out.println(move);
			}*/
			makeMoveIfMyTurn(helperListOfCoord);
			for(Map.Entry<Coordinate,Coordinate>cord : listOfCoordinates.entrySet()) {
				Coordinate current = cord.getValue();
				visited.add(current);
			}
		    gameState = network.getGameState(player.getPlayerID());
		    treasureFound = converter.isTreasureFound(gameState, player.getPlayerID());
		    System.out.println(treasureFound);
		}

	}
}
