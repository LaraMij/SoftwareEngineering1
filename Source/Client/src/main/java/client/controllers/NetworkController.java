package client.controllers;

import java.util.Collection;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import client.converters.NetworkConverter;
import client.map.Coordinate;
import client.map.Field;
import client.models.GameProperties;
import client.movement.EPlayerMove;
import messagesbase.ResponseEnvelope;
import messagesbase.UniquePlayerIdentifier;
import messagesbase.messagesfromclient.EMove;
import messagesbase.messagesfromclient.ERequestState;
import messagesbase.messagesfromclient.PlayerHalfMap;
import messagesbase.messagesfromclient.PlayerHalfMapNode;
import messagesbase.messagesfromclient.PlayerMove;
import messagesbase.messagesfromclient.PlayerRegistration;
import messagesbase.messagesfromserver.GameState;
import reactor.core.publisher.Mono;

public class NetworkController {

	private WebClient baseWebClient;
	private String gameID;
	private String playerID;
	private NetworkConverter converter;

	private static Logger logger = LoggerFactory.getLogger(NetworkController.class);

	public NetworkController(String baseURL, String gameId) {
		
		this.gameID = gameId;
		this.converter = new NetworkConverter();
		this.baseWebClient = WebClient.builder().baseUrl(baseURL + "/games")
				.defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML_VALUE)
				.defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_XML_VALUE).build();
	}

	public void playerRegistration(String firstName, String lastName, String uaccount) {

		PlayerRegistration player = new PlayerRegistration(firstName, lastName, uaccount);

		Mono<ResponseEnvelope> webAccess = baseWebClient.method(HttpMethod.POST).uri("/" + gameID + "/players")
				.body(BodyInserters.fromValue(player)).retrieve().bodyToMono(ResponseEnvelope.class);

		ResponseEnvelope<UniquePlayerIdentifier> resultReg = webAccess.block();

		if (resultReg.getState() == ERequestState.Error) {
			throw new RuntimeException("Client error, errormessage: " + resultReg.getExceptionMessage());
		} else {
			UniquePlayerIdentifier uniqueID = resultReg.getData().get();
			logger.info("player id is" + uniqueID);
			this.playerID = uniqueID.getUniquePlayerID();
		}

	}
	
	public void sendHalfMap(Map<Coordinate,Field> generatedHalfMap) {
		
		PlayerHalfMap playerHalfMap;
		
		playerHalfMap = converter.converMyMapToServerMap(playerID, generatedHalfMap);
		Collection<PlayerHalfMapNode>  playerHalfMapNodes = playerHalfMap.getMapNodes();
		
		System.out.println(playerHalfMapNodes.toString());
		
		Mono<ResponseEnvelope> sendHalfMap = baseWebClient.method(HttpMethod.POST)
				.uri("/" + gameID + "/halfmaps")
				.body(BodyInserters.fromValue(playerHalfMap)) 
				.retrieve()
				.bodyToMono(ResponseEnvelope.class); 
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

	public GameProperties getGameState() {
		
		Mono<ResponseEnvelope> webAccess = baseWebClient.method(HttpMethod.GET)
				.uri("/" + gameID + "/states" + "/" + playerID).retrieve().bodyToMono(ResponseEnvelope.class);

		ResponseEnvelope<GameState> resultReg = webAccess.block();
		GameState gameState = new GameState();

		if (resultReg.getState() == ERequestState.Error) {
			logger.error("Client error, errormessage by getGameState: " + resultReg.getExceptionMessage());
			System.out.println("Client error, errormessage by getGameState: " + resultReg.getExceptionMessage());
		} else {
			if (resultReg.getData().isPresent()) {
				gameState = resultReg.getData().get();

			}
		}
		return converter.getGameProperties(gameState, playerID);
	}
	
	public void sendMove(EPlayerMove move) {
		
		EMove serverMove = converter.convertToServerMove(move);
		PlayerMove playerMove = PlayerMove.of(playerID, serverMove);
		
		Mono<ResponseEnvelope> webAccess = baseWebClient.method(HttpMethod.POST)
				.uri("/" + gameID + "/moves")
				.body(BodyInserters.fromValue(playerMove)).retrieve().bodyToMono(ResponseEnvelope.class);
		
		ResponseEnvelope<UniquePlayerIdentifier> resultReg = webAccess.block();
		

		if (resultReg.getState() == ERequestState.Error) {
			throw new RuntimeException("Client error, errormessage: " + resultReg.getExceptionMessage());
		}else {
			logger.info("move sent");
		} 
	}
	
	/*
    //first time creating game properties gives me back an empty map and i don't want that
	public GameProperties getNewGameProperties() {
		
		return converter.getGameProperties(getGameState(), playerID);
	}
*/
}
