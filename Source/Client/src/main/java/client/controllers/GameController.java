package client.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.exceptions.player.PlayerNotFoundException;
import client.models.GameProperties;
import client.models.HalfMapModel;
import client.movement.GoalFinder;
import client.movement.PathFinder;
import client.player.EPlayerState;
import client.player.Player;

public class GameController {
	
	private final NetworkController network;
	private final HalfMapModel halfMapModel;
	private final Player player;
	private final GameProperties gameProperty;
	private final MoveController moveController;
	private final String gameMode;
	
	private static Logger logger = LoggerFactory.getLogger(GameController.class);

	public GameController(String gameMode, NetworkController network, GameProperties gameProperties, HalfMapModel halfMapModel) {
		this.network = network;
	    this.player = new Player("Lara", "Mijanovic", "laram88");
	    this.gameProperty = gameProperties;
	    this.halfMapModel = halfMapModel;
	    this.moveController = new MoveController(new GoalFinder(), new PathFinder());
	    this.gameMode = gameMode;
	}

	public void playGame() {
		int counter = 0;
		registerPlayer();
		waitForMyTurn();
		sendHalfMapToNetwork();
		waitForMyTurn();
		while(!gameProperty.isGameOver()) {
            
			logger.info("This is move number: " + counter++);
			network.sendMove(moveController.nextMove(gameProperty));
			waitForMyTurn();
		}
	}
	
	private void sendHalfMapToNetwork() {
		this.network.sendHalfMap(this.halfMapModel.createNewHalfMap());
	}

	private void registerPlayer() {
		try {
			network.registerPlayer(player.getFirstName(), player.getLastName(), player.getUaccount());
		} catch (PlayerNotFoundException e) {
			e.printStackTrace();
		}
	}
	
	public void waitForMyTurn() {
		this.updateGameProperties();
		EPlayerState state = gameProperty.getCurrentPlayerState();
		while (state == EPlayerState.WAIT) {
			try {
				Thread.sleep(100);
				updateGameProperties();
				state = gameProperty.getCurrentPlayerState();
				logger.info("Waiting for my turn");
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
