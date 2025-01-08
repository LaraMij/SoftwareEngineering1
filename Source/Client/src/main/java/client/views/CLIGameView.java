package client.views;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Optional;

import client.map.ClientMap;
import client.map.Coordinate;
import client.map.EFortPosition;
import client.map.EPlayerPosition;
import client.map.ETreasure;
import client.map.Field;
import client.models.GameProperties;

//wie kann ich clie testen ? 
public class CLIGameView implements PropertyChangeListener {

	private GameProperties gp;
	private Coordinate treasureCoordinate;

	public CLIGameView(GameProperties gameProperties) {
		// TODO Auto-generated constructor stub
		this.gp = gameProperties;
		gp.addPropertyChangeListener(this);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		System.out.print("propertyChange");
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
		case "gameStatus":
			boolean haveIwon = (boolean) evt.getNewValue();
			if (haveIwon) {
				System.out.println("Game Over! You have won the game!");
			} else {
				System.out.println("Game Over! You have lost the game!");
			}
			break;
		default:
			break;
		}
		updateTreasureCoordinate();
	}

	private void updateTreasureCoordinate() {
		if (treasureCoordinate == null && gp.getCurrentMap().getTreasurePosition().isPresent())
			treasureCoordinate = gp.getCurrentMap().getTreasurePosition().get();
	}

	private void updatePlayerPositionInView(Coordinate newPosition) {
		System.out.println("My player is at position: " + newPosition.getCoordinatesToString());
	}

	private void updateGameStatusInView(boolean gameDone) {
		System.out.println("Game status: " + (gameDone ? "Game is completed." : "Game is ongoing."));
	}

	private void updateMapInView(ClientMap map) {
		System.out.print(printMap(map));
		// write printMap function here instead through map

	}

	private String printMap(ClientMap map) {
		StringBuilder resultString = new StringBuilder();

		for (int y = 0; y < map.getColumns(); y++) {
			StringBuilder topRow = new StringBuilder();
			StringBuilder middleRow = new StringBuilder();
			StringBuilder bottomRow = new StringBuilder();

			for (int x = 0; x < map.getRows(); x++) {
				Coordinate coord = new Coordinate(x, y);
				Field field = map.getClientMap().get(coord);

				String backgroundColor = FieldColor.RESET.getColor();
				String content = " ";

				if (field != null) {
					backgroundColor = getBackgroundColorForField(field);
					content = treasureCoordinate != null && coord.getX() == treasureCoordinate.getX()
							&& coord.getY() == treasureCoordinate.getY() ? GameSmileys.MY_TREASURE.getEmoji()
									: getContentForField(field);
				}

				// Get formatted box
				String[] box = getBox(backgroundColor, content);
				topRow.append(box[0]).append(" ");
				middleRow.append(box[1]).append(" ");
				bottomRow.append(box[2]).append(" ");
			}

			// Append the full row of boxes
			resultString.append(topRow).append("\n");
			resultString.append(middleRow).append("\n");
			resultString.append(bottomRow).append("\n");
		}

		return resultString.toString();
	}

	private String getBackgroundColorForField(Field field) {
		switch (field.getTerrain()) {
		case GRASS:
			return FieldColor.GRASS.getColor();
		case WATER:
			return FieldColor.WATER.getColor();
		case MOUNTAIN:
			return FieldColor.MOUNTAIN.getColor();
		default:
			return FieldColor.RESET.getColor();
		}
	}

	private String getContentForField(Field field) {
		if (field.getPlayerPosition() == EPlayerPosition.MY_PLAYER) {
			return GameSmileys.MY_PLAYER.getEmoji();
		} else if (field.getPlayerPosition() == EPlayerPosition.ENEMY) {
			return GameSmileys.ENEMY.getEmoji();
		} else if (field.getTreasureState() == (ETreasure.MY_TREASURE)) {
			return GameSmileys.MY_TREASURE.getEmoji();
		} else if (field.getFortPosition() == (EFortPosition.MY_FORT)) {
			return GameSmileys.MY_FORT.getEmoji();
		} else if (field.getFortPosition() == (EFortPosition.ENEMY_FORT)) {
			return GameSmileys.ENEMY_FORT.getEmoji();
		} else if (field.getPlayerPosition() == EPlayerPosition.BOTH_PLAYERS) {
			return GameSmileys.BOTH_PLAYERS_ON_THE_SAME_FIELD.getEmoji();
		} else {
			return " ";
		}
	}

	private String[] getBox(String backgroundColor, String content) {
		// Format content to fit within a 2-character space if it’s short or emoji
		String formattedContent = String.format(" %-2s ", content); // Center-align within 4 spaces

		String topRow = backgroundColor + "┌────┐" + FieldColor.RESET.getColor();
		String middleRow = backgroundColor + String.format("│%s│", formattedContent) + FieldColor.RESET.getColor();
		String bottomRow = backgroundColor + "└────┘" + FieldColor.RESET.getColor();

		return new String[] { topRow, middleRow, bottomRow };
	}

}
