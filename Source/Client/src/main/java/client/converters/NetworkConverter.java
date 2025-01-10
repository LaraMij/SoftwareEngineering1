package client.converters;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.exceptions.network.NetworkConverterIllegalArgumentException;
import client.map.ClientMap;
import client.map.Coordinate;
import client.map.EField;
import client.map.EFortPosition;
import client.map.EPlayerPosition;
import client.map.ETreasure;
import client.map.Field;
import client.models.GameProperties;
import client.movement.EPlayerMove;
import client.player.EPlayerState;
import messagesbase.messagesfromclient.EMove;
import messagesbase.messagesfromclient.ETerrain;
import messagesbase.messagesfromclient.PlayerHalfMap;
import messagesbase.messagesfromclient.PlayerHalfMapNode;
import messagesbase.messagesfromserver.EFortState;
import messagesbase.messagesfromserver.EPlayerGameState;
import messagesbase.messagesfromserver.EPlayerPositionState;
import messagesbase.messagesfromserver.ETreasureState;
import messagesbase.messagesfromserver.FullMap;
import messagesbase.messagesfromserver.FullMapNode;
import messagesbase.messagesfromserver.GameState;
import messagesbase.messagesfromserver.PlayerState;

public class NetworkConverter {  

	private static Logger logger = LoggerFactory.getLogger(NetworkConverter.class);
	
	public PlayerHalfMap converMyMapToServerMap(String playerID, Map<Coordinate,Field> halfMap) {
		
		Set<PlayerHalfMapNode> clientHalfMapNodes = new HashSet<>();
		
		for (Map.Entry<Coordinate, Field> field : halfMap.entrySet()) {

			PlayerHalfMapNode newNode = new PlayerHalfMapNode(field.getKey().getX(),
					field.getKey().getY(), field.getValue().isCastleSet(), convertFieldToTerrain(field.getValue().getTerrain()));
			clientHalfMapNodes.add(newNode);
		}
		PlayerHalfMap serverPlayerHalfMap = new PlayerHalfMap(playerID, clientHalfMapNodes);
		return serverPlayerHalfMap;
	}
	
	private ETerrain convertFieldToTerrain(EField terrain) {
		
	    return switch (terrain) {
	        case WATER -> ETerrain.Water;
	        case GRASS -> ETerrain.Grass;
	        case MOUNTAIN -> ETerrain.Mountain;
	    };
	}

	private EField convertTerrainToField(ETerrain terrain) {		
		if (terrain == null) {
			throw new NetworkConverterIllegalArgumentException("Terrain can't be null" );
		}
		return switch (terrain) {
		case Water -> EField.WATER;
		case Grass -> EField.GRASS;
		case Mountain -> EField.MOUNTAIN;
		};
	}

	private EFortPosition convertFortStateToFortPosition(EFortState state) {
		if (state == null) {
			throw new NetworkConverterIllegalArgumentException("FortState can't be null" );
		}
		return switch (state) {
		case EnemyFortPresent -> EFortPosition.ENEMY_FORT;
		case MyFortPresent -> EFortPosition.MY_FORT;
		case NoOrUnknownFortState -> EFortPosition.NO_FORT;
		};
	}

	private ETreasure convertTreasureStateToTreasure(ETreasureState state) {
		if (state == null) {
			throw new NetworkConverterIllegalArgumentException("ETreasureState can't be null" );
		}
		return switch (state) {
		case MyTreasureIsPresent -> ETreasure.MY_TREASURE;
		case NoOrUnknownTreasureState -> ETreasure.NO_TREASURE;
		};
	}

	private EPlayerPosition convertPlayerPositionStateToPlayerPosition(EPlayerPositionState position) {
		if (position == null) {
			throw new NetworkConverterIllegalArgumentException("EPlayerPositionState can't be null" );
		}
		return switch (position) {
		case MyPlayerPosition -> EPlayerPosition.MY_PLAYER;
		case EnemyPlayerPosition -> EPlayerPosition.ENEMY;
		case NoPlayerPresent -> EPlayerPosition.NO_PLAYER;
		case BothPlayerPosition -> EPlayerPosition.BOTH_PLAYERS;
		};
	}
	
	private EPlayerState convertPlayerGameStateToPlayerState(EPlayerGameState playerState) {
		if (playerState == null) {
			throw new NetworkConverterIllegalArgumentException("EPlayerGameState can't be null" );
		}
		return switch(playerState) {
			case MustWait -> EPlayerState.WAIT;
			case MustAct -> EPlayerState.ACT;
			case Won -> EPlayerState.WON;
			case Lost -> EPlayerState.LOST;
		};
	}
	
	public EPlayerState getPlayerStateUpdate(GameState gameState, String playerID) {

		EPlayerGameState playerState = gameState.getPlayers().stream()
				.filter(p -> p.getUniquePlayerID().equals(playerID)).map(PlayerState::getState).findFirst()
				.orElse(EPlayerGameState.MustWait);

		return convertPlayerGameStateToPlayerState(playerState);
	}
	
	public boolean isTreasureFound(GameState serverState, String playerID) {
		
		for (PlayerState player : serverState.getPlayers()) {
			if (player.getUniquePlayerID().equals(playerID)) {
				return player.hasCollectedTreasure();
			}
		}
		throw new IllegalArgumentException("Player not found with ID: " + playerID);
	}
	
	public EMove convertToServerMove(EPlayerMove move) {
		return switch(move) {
		case UP -> EMove.Up;
		case DOWN -> EMove.Down;
		case LEFT -> EMove.Left;
		case RIGHT -> EMove.Right;
		};
	}

	public ClientMap convertGameMap(GameState serverState) {
		
		Set<Integer> setOfXs = new HashSet<>();
		Set<Integer> setOfYs = new HashSet<>();
		FullMap serverMap = serverState.getMap();
		Map<Coordinate, Field> myMap = new HashMap<>();
		Collection<FullMapNode> serverMapNodes = serverMap.getMapNodes();
		List<FullMapNode> listOfServerMapNodes = new ArrayList<>(serverMapNodes);

		for (int i = 0; i < listOfServerMapNodes.size(); i++) {
			FullMapNode currentNode = listOfServerMapNodes.get(i);
			EField currentTerrain = convertTerrainToField(currentNode.getTerrain());
			EFortPosition currentFortPosition = convertFortStateToFortPosition(currentNode.getFortState());
			ETreasure currentTreasureState = convertTreasureStateToTreasure(currentNode.getTreasureState());
			EPlayerPosition currentPosition = convertPlayerPositionStateToPlayerPosition(
					currentNode.getPlayerPositionState());

			if (currentPosition == EPlayerPosition.MY_PLAYER || currentPosition == currentPosition.BOTH_PLAYERS) {
				logger.info("my position from server is " + currentNode.toString());
			}

			setOfXs.add(currentNode.getX());
			setOfYs.add(currentNode.getY());
			Field currentField = new Field(currentTerrain, currentFortPosition, currentTreasureState, currentPosition);
			Coordinate currentCoordinate = new Coordinate(currentNode.getX(), currentNode.getY());
			myMap.put(currentCoordinate, currentField);

		}

		logger.info("set of x size {}, set of y size {}", setOfXs.size(), setOfYs.size());
		ClientMap convertedMap = new ClientMap(myMap, setOfXs.size(), setOfYs.size());
		return convertedMap;

	}

	public GameProperties getGameProperties(GameState gameState, String playerID) {
		
		ClientMap newMap = convertGameMap(gameState);
		EPlayerState newState = getPlayerStateUpdate(gameState, playerID);
		boolean myTreasureFound = isTreasureFound(gameState, playerID);

		GameProperties gameProperties = new GameProperties(newMap, myTreasureFound, newState);

		return gameProperties;
	}
}
