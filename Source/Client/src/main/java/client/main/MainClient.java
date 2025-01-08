package client.main;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import client.controllers.GameController;
import client.controllers.NetworkController;
import client.models.GameProperties;
import client.views.CLIGameView;


public class MainClient {

	public static void main(String[] args) {
		
		Logger logger = LoggerFactory.getLogger(MainClient.class);  
		GameController controller;
		NetworkController networkController;
		GameProperties gameProperties = new GameProperties();
		CLIGameView view = new CLIGameView(gameProperties);
		
	    
		try {
   
			String gameMode = args[0];
			String baseUrl = args[1];
			String gameId = args[2];
			
			networkController = new NetworkController(baseUrl, gameId);
			controller = new GameController(gameMode, networkController ,gameProperties);
			controller.playGame();
	
			
			
		} catch (Exception e) {
			logger.info("Error in MainClient: " + e.getMessage() );
			System.out.println("Error in MainClient: " + e.getMessage()  );
			e.printStackTrace();
		}

	}
}


