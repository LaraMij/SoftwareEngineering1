package viewData;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Map;

import mapData.ClientMap;
import mapData.Coordinate;
import mapData.EField;
import mapData.Field;
import modelData.GameProperties;

public class CLIGameView implements PropertyChangeListener {
	private GameProperties gp;
    public CLIGameView(GameProperties gameProperties) {
		// TODO Auto-generated constructor stub
    	this.gp = gameProperties;
    	gp.addPropertyChangeListener(this);
	}

	@Override
    public void propertyChange(PropertyChangeEvent evt) {
        switch (evt.getPropertyName()) {
            case "playerPosition":
                updatePlayerPositionInView((Coordinate) evt.getNewValue());
                break;
            case "gameDone":
                updateGameStatusInView((boolean) evt.getNewValue());
                break;
            case "map":
                System.out.println("Map updated.");
                updateMapInView((ClientMap) evt.getNewValue());
                break;
            default:
                break;
        }
    }
    
    private void updatePlayerPositionInView(Coordinate newPosition) {
        System.out.println("My player is at position: "+ newPosition.getCoordinatesToString());
    }

    private void updateGameStatusInView(boolean gameDone) {
    	    System.out.println("Game status: " + (gameDone ? "Game is completed." : "Game is ongoing."));
    }

    private void updateMapInView(ClientMap map) {
    	
      //   map.printMap();
    	
    }
}