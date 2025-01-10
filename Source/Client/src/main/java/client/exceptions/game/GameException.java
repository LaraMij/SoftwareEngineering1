package client.exceptions.game;

import client.exceptions.BaseException;

public class GameException extends BaseException {
	
	private final static String GAME_BASE_MESSAGE = "exception called during the game";

	public GameException(String message) {
		super(message);
	}
	
	public GameException() {
		super(GAME_BASE_MESSAGE);
	}

}
