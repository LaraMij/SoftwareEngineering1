package client.exceptions.player;

public class PlayerNotFoundException extends PlayerException{
	
	private static final String PLAYER_NOT_FOUND_MESSAGE = "Player should be registered, but was not found in GameState";
	
	public PlayerNotFoundException() {
		super(PLAYER_NOT_FOUND_MESSAGE);
	}
}
