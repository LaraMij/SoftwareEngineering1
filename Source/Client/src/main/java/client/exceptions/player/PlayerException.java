package client.exceptions.player;

public class PlayerException extends Exception {
	
	private static final String PLAYER_BASE_MESSAGE = "There is an issue the player";


	public PlayerException(String message) {
		super(message);
	}
	
	public PlayerException() {
		super(PLAYER_BASE_MESSAGE);
	}
}
