package client.models;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import client.map.ClientMap;
import client.map.Coordinate;
import client.map.EPlayerPosition;
import client.player.EPlayerState;

public class GameProperties {
	private ClientMap currentMap;
	private boolean treasureFound;
	private boolean emptiedPathAfterTreasureFound = false;
	private EPlayerState currentPlayerState;
	private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    
	public GameProperties(ClientMap currentMap, boolean treasureFound, EPlayerState currentPlayerState) {
		super();
		this.currentMap = currentMap;
		this.treasureFound = treasureFound;
		this.currentPlayerState = currentPlayerState;
	}
	
	public GameProperties() {
		this.currentMap = new ClientMap();
		this.treasureFound = false;
		this.currentPlayerState = EPlayerState.WAIT;
	}

	public void addPropertyChangeListener(PropertyChangeListener listener) {
		support.addPropertyChangeListener(listener);
	}

	public void removePropertyChangeListener(PropertyChangeListener listener) {
		support.removePropertyChangeListener(listener);
	}

	public ClientMap getCurrentMap() {
		return currentMap;
	}

	// map model
	public void setCurrentMap(ClientMap newMap) {
		ClientMap oldMap = this.currentMap;
		this.currentMap = newMap;
		System.out.print("i am here");
		support.firePropertyChange("map", oldMap, newMap);
	
	}

	public Coordinate getMyPlayerPosition() {
		return this.currentMap.getMyPlayerPosition();
	}

	public boolean isTreasureFound() {
		return treasureFound;
	}
	public void setEmptiedPathAfterTreasureFound(boolean emptiedPathAfterTreasureFound) {
		this.emptiedPathAfterTreasureFound = emptiedPathAfterTreasureFound;
	}
	
	public boolean getEmptiedPathAfterTreasureFound() {
		return emptiedPathAfterTreasureFound;
	}

	public void setTreasureFound(boolean treasureFound) {
		this.treasureFound = treasureFound;
	}

	public EPlayerState getCurrentPlayerState() {
		return currentPlayerState;
	}

	public void setCurrentPlayerState(EPlayerState newCurrentPlayerState) {
		EPlayerState oldState = this.currentPlayerState;
		this.currentPlayerState = newCurrentPlayerState;
		support.firePropertyChange("playerState", oldState, newCurrentPlayerState);
	}

	public void updateProperties(GameProperties newProperty) {
		// TODO Auto-generated method stub
		this.setTreasureFound(newProperty.treasureFound);
		this.setCurrentMap(newProperty.currentMap);
		this.setCurrentPlayerState(newProperty.currentPlayerState);
	}
	
	public boolean isGameOver() {
		 if(this.currentPlayerState.equals(EPlayerState.WON) || this.currentPlayerState.equals(EPlayerState.LOST)) {
			 notifyHaveIwon(currentPlayerState.equals(EPlayerState.WON));
			 return true;
		 }
		 return false;
	}
	
	public void notifyHaveIwon(boolean iWon) {
		support.firePropertyChange("gameStatus", null , iWon);
	}
}
