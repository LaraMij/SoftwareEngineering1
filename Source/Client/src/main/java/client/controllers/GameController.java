package client.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.models.GameProperties;
import client.movement.GoalFinder;
import client.movement.PathFinder;
import client.player.EPlayerState;
import client.player.Player;

public class GameController {
	
	private NetworkController network;
	private MapController mapController;
	private Player player;
	private GameProperties gameProperty;
	private MoveController moveController;
	
	private static Logger logger = LoggerFactory.getLogger(GameController.class);

	public GameController(String gameMode, NetworkController network, GameProperties gameProperties) {
		
		this.network = network;
	    this.player = new Player("Lara", "Mijanovic", "laram88");
	    this.gameProperty = gameProperties;
	    this.mapController = new MapController();
	    this.moveController = new MoveController(new GoalFinder(), new PathFinder());
	}

	public void playGame() {
		registerPlayer();
		waitForMyTurn();
		sendHalfMapToNetwork();
		while(true) {
			waitForMyTurn();
			checkIfGameOver(gameProperty.isGameOver());
			network.sendMove(moveController.nextMove(gameProperty));
			updateGameProperties();
		}
	}
	
	private void checkIfGameOver(boolean isGameOver) {
		if(isGameOver) {
			System.exit(0);
		}
	}
	
	private void sendHalfMapToNetwork() {
		this.network.sendHalfMap(this.mapController.createNewHalfMap());
	}

	private void registerPlayer() {
		network.playerRegistration(player.getFirstName(), player.getLastName(), player.getUaccount());
	}
	
	public void waitForMyTurn() {
		this.updateGameProperties();
		EPlayerState state = gameProperty.getCurrentPlayerState();
		while (state == EPlayerState.WAIT) {
			try {
				Thread.sleep(100);
				updateGameProperties();
				state = gameProperty.getCurrentPlayerState();
				logger.info("waiting");
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
	
	public void updateGameProperties() {
		GameProperties newProperty = network.getGameState();
		gameProperty.updateProperties(newProperty);
	}
	

}
