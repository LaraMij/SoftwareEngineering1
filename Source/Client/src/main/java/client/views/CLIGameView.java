package client.views;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;


import client.map.ClientMap;
import client.map.Coordinate;

import client.models.GameProperties;


public class CLIGameView implements PropertyChangeListener {

	private GameProperties gameProperties;
	private Coordinate treasureCoordinate;
	private MapPrinter mapPrinter = new MapPrinter();

	public CLIGameView(GameProperties gameProperties) {
		// TODO Auto-generated constructor stub
		this.gameProperties = gameProperties;
		gameProperties.addPropertyChangeListener(this);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		System.out.print("propertyChange");
		switch (evt.getPropertyName()) {
		case "playerPosition":
			System.out.println(updatePlayerPositionInView((Coordinate) evt.getNewValue()));
			break;
		case "gameDone":
			System.out.println(updateGameStatusInView((boolean) evt.getNewValue()));
			break;
		case "map":
			System.out.println("Map updated. Current map bellow:");
			updateMapInView((ClientMap) evt.getNewValue());
			break;
		case "gameStatus":
			boolean haveIwon = (boolean) evt.getNewValue();
			System.out.println(updateWonOrLostInView(haveIwon));
			break;
		default:
			break;
		}
		updateTreasureCoordinate();
	}

	private String updateWonOrLostInView(boolean haveIwon) {
		// TODO Auto-generated method stub
		if (haveIwon) {
			return "Game Over! You have won the game!";
		} else {
			return "Game Over! You have lost the game!";
		}
	}

	private Coordinate updateTreasureCoordinate() {
		if (treasureCoordinate == null && gameProperties.getCurrentMap().getTreasurePosition().isPresent())
			treasureCoordinate = gameProperties.getCurrentMap().getTreasurePosition().get();
		return treasureCoordinate;
	}

	private String updatePlayerPositionInView(Coordinate newPosition) {
		return "My player is at position: " + newPosition.getCoordinatesToString();
	}

	private String updateGameStatusInView(boolean gameDone) {
		return "Game status: " + (gameDone ? "Game is completed." : "Game is ongoing.");
	}

	private void updateMapInView(ClientMap map) {
		System.out.print(mapPrinter.printMap(map,updateTreasureCoordinate()));
	}
}
