package client.views;

import java.util.Map;
import java.util.Optional;

import client.map.ClientMap;
import client.map.Coordinate;
import client.map.EFortPosition;
import client.map.EPlayerPosition;
import client.map.ETreasure;
import client.map.Field;

public class MapPrinter { 
	private Coordinate treasureCoordinate;
	private Optional<Coordinate> enemyCastleCoordinate = Optional.empty();

	public String printHalfMap(Map<Coordinate, Field> halfMap) {
		StringBuilder resultString = new StringBuilder();

		int maxRow = halfMap.keySet().stream().mapToInt(Coordinate::getX).max().orElse(0);
		int maxCol = halfMap.keySet().stream().mapToInt(Coordinate::getY).max().orElse(0);

		for (int y = 0; y <= maxCol; y++) {
			StringBuilder topRow = new StringBuilder();
			StringBuilder middleRow = new StringBuilder();
			StringBuilder bottomRow = new StringBuilder();

			for (int x = 0; x <= maxRow; x++) {
				Coordinate coord = new Coordinate(x, y);
				Field field = halfMap.get(coord);

				String backgroundColor = FieldColor.RESET.getColor();
				String content = " ";

				if (field != null) {
					backgroundColor = getBackgroundColorForField(field, coord);
					content = getContentForField(field);
				}
				
				String[] box = getBox(backgroundColor, content);
				topRow.append(box[0]).append(" ");
				middleRow.append(box[1]).append(" ");
				bottomRow.append(box[2]).append(" ");
			}

			resultString.append(topRow).append("\n");
			resultString.append(middleRow).append("\n");
			resultString.append(bottomRow).append("\n");
		}

		return resultString.toString();
	}

	public String printMap(ClientMap map, Coordinate treasureCoordinate) {
		StringBuilder resultString = new StringBuilder();
		
        treasureCoordinate = this.treasureCoordinate;
        
		if (map.getEnemyCastlePosition().isPresent()) {
			this.enemyCastleCoordinate = map.getEnemyCastlePosition();
		}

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
					backgroundColor = getBackgroundColorForField(field, coord);
					content = treasureCoordinate != null && coord.getX() == treasureCoordinate.getX()
							&& coord.getY() == treasureCoordinate.getY() ? GameSmileys.MY_TREASURE.getEmoji()
									: getContentForField(field);
				}

				String[] box = getBox(backgroundColor, content);
				topRow.append(box[0]).append(" ");
				middleRow.append(box[1]).append(" ");
				bottomRow.append(box[2]).append(" ");
			}

			resultString.append(topRow).append("\n");
			resultString.append(middleRow).append("\n");
			resultString.append(bottomRow).append("\n");
		}

		return resultString.toString();
	}

	private String getBackgroundColorForField(Field field, Coordinate coord) {

		if (enemyCastleCoordinate.isPresent() && coord.equals(enemyCastleCoordinate.get())) {
			return FieldColor.ENEMY_CASTLE_FOUND.getColor();
		}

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
	
	// here i am formating the boxes so the emojies wouldn't deform them 
	// i learned about it here: https://en.wikipedia.org/wiki/Box-drawing_characters
	// and here https://symbl.cc/en/unicode/blocks/box-drawing/

	private String[] getBox(String backgroundColor, String content) {
		String formattedContent = String.format(" %-2s ", content); 

		String topRow = backgroundColor + "┌────┐" + FieldColor.RESET.getColor();
		String middleRow = backgroundColor + String.format("│%s│", formattedContent) + FieldColor.RESET.getColor();
		String bottomRow = backgroundColor + "└────┘" + FieldColor.RESET.getColor();

		return new String[] { topRow, middleRow, bottomRow };
	}
}
