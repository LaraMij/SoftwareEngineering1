package modelData;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import mapData.ClientMap;
import mapData.Coordinate;
import playerData.EPlayerState;
public class GameProperties {
	private ClientMap currentMap;
    private Coordinate myPlayersPosition;
    private boolean gameDone;
    private boolean treasureFound;
   // private boolean castleFound;
    private EPlayerState currentPlayerState;
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    
    public GameProperties() {
      this.currentMap = new ClientMap();
      this.myPlayersPosition= new Coordinate();
      this.gameDone=false;
      this.treasureFound=false;
    //  this.castleFound=false;
      this.currentPlayerState=EPlayerState.WAIT;
    }
    

    public GameProperties(ClientMap currentMap, boolean treasureFound,EPlayerState currentPlayerState) {
		super();
		this.currentMap = currentMap;
		this.treasureFound = treasureFound;
		this.currentPlayerState = currentPlayerState;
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

	public void setCurrentMap(ClientMap newMap) {
        ClientMap oldMap = this.currentMap;
        this.currentMap = newMap;
        support.firePropertyChange("map", oldMap, newMap);
	}

	public Coordinate getMyPlayersPosition() {
		return myPlayersPosition;
	}

	public void setMyPlayersPosition(Coordinate myNewPlayersPosition) {
		Coordinate oldPosition = this.myPlayersPosition;
		this.myPlayersPosition = myNewPlayersPosition;
		support.firePropertyChange("playerPosition",oldPosition,myNewPlayersPosition);
	}

	public boolean isGameDone() {
		return gameDone;
	}

	public void setGameDone(boolean newGameDone) {
		boolean oldGameDone = this.gameDone;
		this.gameDone = newGameDone;
		support.firePropertyChange("gameDone",oldGameDone,newGameDone);
	}

	public boolean isTreasureFound() {
		return treasureFound;
	}

	public void setTreasureFound(boolean treasureFound) {
		this.treasureFound = treasureFound;
	}
/*
	public boolean isCastleFound() {
		return castleFound;
	}

	public void setCastleFound(boolean castleFound) {
		this.castleFound = castleFound;
	}*/

	public EPlayerState getCurrentPlayerState() {
		return currentPlayerState;
	}

	public void setCurrentPlayerState(EPlayerState newCurrentPlayerState) {
		EPlayerState oldState = this.currentPlayerState;
		this.currentPlayerState = newCurrentPlayerState;
		support.firePropertyChange("playerState",oldState,newCurrentPlayerState);
	}


	public void updateProperties(GameProperties newProperty) {
		// TODO Auto-generated method stub
		this.setTreasureFound(newProperty.treasureFound);
		this.setCurrentMap(newProperty.currentMap);
		this.setCurrentPlayerState(newProperty.currentPlayerState);
	}


}
