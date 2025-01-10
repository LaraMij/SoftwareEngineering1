package client.map;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClientMap {

	private static final Logger logger = LoggerFactory.getLogger(ClientMap.class);
	private final Map<Coordinate, Field> clientMap;
	private final int rows;
	private final int columns;

	public ClientMap(Map<Coordinate, Field> clientMap, int rows, int columns) {
		super();
		this.clientMap = clientMap;
		this.rows = rows;
		this.columns = columns;
		logger.info("new fullmap is created");
	}

	public ClientMap() {
		this(new HashMap<>(), 0, 0);
		logger.info("empty map is created");
	}

	public int getRows() {
		return rows;
	}

	public int getColumns() {
		return columns;
	}

	public Map<Coordinate, Field> getClientMap() {
		return clientMap;
	}

	public Coordinate getMyPlayerPosition() {
		Coordinate myPosition = null;
		for (Map.Entry<Coordinate, Field> entry : clientMap.entrySet()) {
			Field field = entry.getValue();
			if (field.getPlayerPosition() == EPlayerPosition.MY_PLAYER
					|| field.getPlayerPosition() == EPlayerPosition.BOTH_PLAYERS) {
				myPosition = new Coordinate(entry.getKey().getX(), entry.getKey().getY());
			}
		}
		if (myPosition == null) {
			logger.error("my position was not found in clientmap");
		}
		return myPosition;
	}

	public Optional<Coordinate> getTreasurePosition() {
		for (Map.Entry<Coordinate, Field> entry : clientMap.entrySet()) {
			if (entry.getValue().isTreasureHere()) {
				return Optional.of(entry.getKey());
			}
		}
		return Optional.empty();
	}

	public Optional<Coordinate> getEnemyCastlePosition() {
		for (Map.Entry<Coordinate, Field> entry : clientMap.entrySet()) {
			if (entry.getValue().isEnemyCastleHere()) {
				return Optional.of(entry.getKey());
			}
		}
		return Optional.empty();
	}

	public boolean isCoordinateInMapBorders(Coordinate coord) {
		return coord.getX() >= 0 && coord.getX() < rows && coord.getY() >= 0 && coord.getY() < columns;
	}
}
