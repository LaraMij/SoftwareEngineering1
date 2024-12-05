package networkData;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import controllerData.NetworkController;

import java.util.Map.Entry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import aiData.EPlayerMove;
import halfMapGeneration.HalfMapGenerator;
import halfMapGeneration.MapValidator;
import mapData.ClientMap;
import mapData.Coordinate;
import mapData.EField;
import mapData.EFortPosition;
import mapData.EPlayerPosition;
import mapData.EPlayerPosition;
import mapData.ETreasure;
import mapData.Field;
import messagesbase.ResponseEnvelope;
import messagesbase.messagesfromclient.EMove;
import messagesbase.messagesfromclient.ETerrain;
import messagesbase.messagesfromclient.PlayerHalfMap;
import messagesbase.messagesfromclient.PlayerHalfMapNode;
import messagesbase.messagesfromserver.EFortState;
import messagesbase.messagesfromserver.EPlayerGameState;
import messagesbase.messagesfromserver.FullMap;
import messagesbase.messagesfromserver.FullMapNode;
import messagesbase.messagesfromserver.GameState;
import messagesbase.messagesfromserver.PlayerState;
import modelData.GameProperties;
import messagesbase.messagesfromserver.ETreasureState;
import messagesbase.messagesfromserver.EPlayerPositionState;
import playerData.EPlayerState;

//TODO gamestate to gameproperties
public class NetworkConverter {
private HalfMapGenerator map = new HalfMapGenerator();
private static Logger logger = LoggerFactory.getLogger(NetworkConverter.class);

public PlayerHalfMap converMyMapToServerMap(String playerID) {
	Set<PlayerHalfMapNode> clientHalfMapNodes = new HashSet<>();
	map.generateHalfMap();
	
	for (Map.Entry<Coordinate, Field> field : map.generatedHalfMap.entrySet()) {

		PlayerHalfMapNode newNode = new PlayerHalfMapNode(field.getKey().getX(),
				field.getKey().getY(), field.getValue().isCastleSet(), convertToTargetEnum(field.getValue().getTerrain()));
		clientHalfMapNodes.add(newNode);
	}
	PlayerHalfMap serverPlayerHalfMap = new PlayerHalfMap(playerID, clientHalfMapNodes);
	return serverPlayerHalfMap;
}



private ETerrain convertToTargetEnum(EField terrain) {
    return switch (terrain) {
        case WATER -> ETerrain.Water;
        case GRASS -> ETerrain.Grass;
        case MOUNTAIN -> ETerrain.Mountain;
    };
}

private EPlayerGameState getPlayerStateUpdate(EPlayerState state) {
	return switch(state) {
	case WAIT -> EPlayerGameState.MustWait;
	case ACT -> EPlayerGameState.MustAct;
	case LOST -> EPlayerGameState.Lost;
	case WON -> EPlayerGameState.Won;
	};
}

private EField convertTerrainToField(ETerrain terrain) {
	if (terrain == null) {
	    throw new IllegalArgumentException("Invalid terrain type for node: " + terrain.toString());}
    return switch (terrain) {
    case Water -> EField.WATER;
    case Grass -> EField.GRASS;
    case Mountain -> EField.MOUNTAIN;
};
}

private EFortPosition convertFortStateToFortPosition(EFortState state) {
    return switch (state) {
    case EnemyFortPresent -> EFortPosition.ENEMY_FORT;
    case MyFortPresent -> EFortPosition.MY_FORT;
    case NoOrUnknownFortState -> EFortPosition.NO_FORT;
};
}

public ETreasure convertTreasureStateToTreasure(ETreasureState state) {
    return switch (state) {
    case MyTreasureIsPresent -> ETreasure.MY_TREASURE;
    case NoOrUnknownTreasureState -> ETreasure.NO_TREASURE;
};
}

public EPlayerPosition convertToMyPlayerPosition(EPlayerPositionState position) {
	return switch(position) {
	case MyPlayerPosition -> EPlayerPosition.MY_PLAYER;
	case EnemyPlayerPosition -> EPlayerPosition.ENEMY;
	case NoPlayerPresent -> EPlayerPosition.NO_PLAYER;
	case BothPlayerPosition -> EPlayerPosition.BOTH_PLAYERS;
	};
}

public EMove convertToServerMove(EPlayerMove move) {
	return switch(move) {
	case UP -> EMove.Up;
	case DOWN -> EMove.Down;
	case LEFT -> EMove.Left;
	case RIGHT -> EMove.Right;
	};
}

public EPlayerState getPlayerStateUpdate(GameState gameState, String playerId) {
	
	EPlayerGameState playerState = gameState.getPlayers()
            								.stream()
            								.filter(p -> p.getUniquePlayerID().equals(playerId))
            								.map(PlayerState::getState).findFirst().orElse(EPlayerGameState.MustWait);
	
	return switch(playerState) {
	case MustWait -> EPlayerState.WAIT;
	case MustAct -> EPlayerState.ACT;
	case Won -> EPlayerState.WON;
	case Lost -> EPlayerState.LOST;
	};
}

public boolean isTreasureFound(GameState serverState, String playerID) {
	 for (PlayerState player : serverState.getPlayers()) {
	        if (player.getUniquePlayerID().equals(playerID)) {
	            return player.hasCollectedTreasure();
	        }
	    }
	    throw new IllegalArgumentException("Player not found with ID: " + playerID);
}




public ClientMap convertGameMap(GameState serverState) {
	Set<Integer> setOfXs = new HashSet<>();
	Set<Integer> setOfYs = new HashSet<>();
	GameState gameState = serverState;
	FullMap serverMap = gameState.getMap();
	Map<Coordinate, Field> myMap = new HashMap<>();
//    Map<EPlayerPosition,Coordinate>allPlayerPositionsOnClientMap = new HashMap<>();
	Collection<FullMapNode> serverMapNodes = serverMap.getMapNodes();
	List<FullMapNode> listOfServerMapNodes = new ArrayList<>(serverMapNodes);
	Coordinate myPlayerIsHere = new Coordinate();
	
	
	for (int i = 0; i < listOfServerMapNodes.size(); i++) {
		FullMapNode currentNode = listOfServerMapNodes.get(i);
		if (currentNode == null) {
			System.err.println("Null node at index " + i);
			continue; // Skip this node
		}
		// Field(EField terrain, EFortPosition fortPosition, ETreasureState
		// treasureState, EPlayerPosition playerPosition) {
		EField currentTerrain = convertTerrainToField(currentNode.getTerrain());
		EFortPosition currentFortPosition = convertFortStateToFortPosition(currentNode.getFortState());
		ETreasure currentTreasureState = convertTreasureStateToTreasure(currentNode.getTreasureState());
		EPlayerPosition currentPosition = convertToMyPlayerPosition(currentNode.getPlayerPositionState());
		
		if (currentPosition == EPlayerPosition.MY_PLAYER || currentPosition == currentPosition.BOTH_PLAYERS) {
			System.out.println("my position from server is " + currentNode.toString());
		}
		
		setOfXs.add(currentNode.getX());
		setOfYs.add(currentNode.getY());
		Field currentField = new Field(currentTerrain, currentFortPosition, currentTreasureState, currentPosition);
		Coordinate currentCoordinate = new Coordinate(currentNode.getX(), currentNode.getY());
		myMap.put(currentCoordinate, currentField);
		// allPlayerPositionsOnClientMap.put(currentPosition,currentCoordinate);
	}

	logger.info("set of x size {}, set of y size {}", setOfXs.size(), setOfYs.size());
	ClientMap convertedMap = new ClientMap(myMap, setOfXs.size(), setOfYs.size());
	return convertedMap;
	// convertedMap.determineMyHalfOfFullMap(myPlayerIsHere,setOfXs.size(),setOfYs.size());
}

public GameProperties getGameProperties(GameState gameState, String playerID) {
	ClientMap newMap = convertGameMap(gameState);
	EPlayerState newState = getPlayerStateUpdate(gameState, playerID);
	boolean myTreasureFound = isTreasureFound(gameState, playerID);
	
	GameProperties gp = new GameProperties(newMap,myTreasureFound,newState);
	
	return gp;
}	

}