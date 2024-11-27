package controllerData;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import aiData.EPlayerMove;
import halfMapGeneration.HalfMapGenerator;
import messagesbase.ResponseEnvelope;
import messagesbase.UniquePlayerIdentifier;
import messagesbase.messagesfromclient.EMove;
import messagesbase.messagesfromclient.ERequestState;
import messagesbase.messagesfromclient.PlayerHalfMap;
import messagesbase.messagesfromclient.PlayerHalfMapNode;
import messagesbase.messagesfromclient.PlayerMove;
import messagesbase.messagesfromclient.PlayerRegistration;
import messagesbase.messagesfromserver.EPlayerGameState;
import messagesbase.messagesfromserver.GameState;
import messagesbase.messagesfromserver.FullMap;
import networkData.NetworkConverter;
import playerData.EPlayerState;
import reactor.core.publisher.Mono;


public class NetworkController {
	private WebClient baseWebClient;
	private String gameID;
	private NetworkConverter converter = new NetworkConverter();
	private static Logger logger = LoggerFactory.getLogger(NetworkConverter.class);  
	
	public NetworkController(String baseURL, String gameID) {
		this.gameID = gameID;
		this.baseWebClient = WebClient.builder().baseUrl(baseURL + "/games")
				.defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML_VALUE)
				.defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_XML_VALUE).build();
	}
	
	public String getGameID() {
		return this.gameID;
	}

	public String playerRegistration(PlayerRegistration player) {
		

		Mono<ResponseEnvelope> webAccess = baseWebClient.method(HttpMethod.POST).uri("/" + gameID + "/players")
				.body(BodyInserters.fromValue(player)).retrieve().bodyToMono(ResponseEnvelope.class);

		ResponseEnvelope<UniquePlayerIdentifier> resultReg = webAccess.block();

		if (resultReg.getState() == ERequestState.Error) {
			throw new RuntimeException("Client error, errormessage: " + resultReg.getExceptionMessage());
		} else {
			UniquePlayerIdentifier uniqueID = resultReg.getData().get();
			logger.info("player id is" + uniqueID);
			return uniqueID.getUniquePlayerID();
		}
	}
	
	public void sendHalfMap(String playerID) {
		//Boolean success = false;
		
		//System.out.println("try to send map 1");
		PlayerHalfMap playerHalfMap;
		//System.out.println("setMade");
		
		playerHalfMap = converter.converMyMapToServerMap(playerID);
		Collection<PlayerHalfMapNode>  playerHalfMapNodes = playerHalfMap.getMapNodes();
		
		System.out.println(playerHalfMapNodes.toString());
		
		Mono<ResponseEnvelope> sendHalfMap = baseWebClient.method(HttpMethod.POST)
				.uri("/" + gameID + "/halfmaps")
				.body(BodyInserters.fromValue(playerHalfMap)) // specify the data which is set to the server
				.retrieve()
				.bodyToMono(ResponseEnvelope.class); // specify the object returned by the server
		System.out.println("Success in Half Map");
		ResponseEnvelope resultReg = sendHalfMap.block();
		
		if (resultReg.getState() == ERequestState.Error) {
			System.out.println(resultReg.getExceptionMessage());
			
		} else {
			//System.out.println("Sending half map worked!");
			logger.info("sending Half-Map worked");
		}
		
	//	System.out.println("network map done!!");
	}
	
public EPlayerState getGameUpdate(String playerID) {
		
	Mono<ResponseEnvelope> webAccess = baseWebClient.method(HttpMethod.GET).uri("/" + gameID + "/states" + "/" +playerID) 
			.retrieve().bodyToMono(ResponseEnvelope.class); 

	ResponseEnvelope<GameState> resultReg = webAccess.block();
	
	if (resultReg.getState() == ERequestState.Error) {
		logger.error("Client error, errormessage by getGameUpdateToSendMap: " + resultReg.getExceptionMessage());
	} else {
		if(resultReg.getData().isPresent()) {
			return converter.getPlayerStateUpdate(resultReg, playerID);
		}else {
			getGameUpdate(playerID);
		}
	}
	return EPlayerState.WAIT;
		
	}
	
public GameState getGameState(String playerID) {
	Mono<ResponseEnvelope> webAccess = baseWebClient.method(HttpMethod.GET).uri("/" + gameID + "/states" + "/" +playerID) 
			.retrieve().bodyToMono(ResponseEnvelope.class); 

	ResponseEnvelope<GameState> resultReg = webAccess.block();
	GameState gameState = new GameState();
	
	if (resultReg.getState() == ERequestState.Error) {
		logger.error("Client error, errormessage by getGameState: " + resultReg.getExceptionMessage());
	} else {
		if(resultReg.getData().isPresent()) {
			gameState = resultReg.getData().get();
			
		}else {
			getGameState(playerID);
		}
	}
        return gameState;
}


public void sendMove(PlayerMove move) {
	

	Mono<ResponseEnvelope> webAccess = baseWebClient.method(HttpMethod.POST)
			.uri("/" + gameID + "/moves")
			.body(BodyInserters.fromValue(move)).retrieve().bodyToMono(ResponseEnvelope.class);
	
	ResponseEnvelope<UniquePlayerIdentifier> resultReg = webAccess.block();
	

	if (resultReg.getState() == ERequestState.Error) {
		throw new RuntimeException("Client error, errormessage: " + resultReg.getExceptionMessage());
	}else {
		logger.info("move sent");
	} 
}

}
