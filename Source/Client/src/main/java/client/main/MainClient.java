package client.main;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import client.controllers.GameController;
import client.controllers.NetworkController;
import client.halfMap.HalfMapGenerator;
import client.models.GameProperties;
import client.models.HalfMapModel;
import client.views.CLIGameView;
import client.views.CLIHalfMapView;
import client.views.CLINotificationView;


public class MainClient {

	public static void main(String[] args) {
	
		GameController controller;
		NetworkController networkController;
		HalfMapModel halfMapModel = new HalfMapModel();
		GameProperties gameProperties = new GameProperties();
		CLIGameView view = new CLIGameView(gameProperties);
		CLIHalfMapView halfMapView = new CLIHalfMapView(halfMapModel);
		CLINotificationView notificationView = new CLINotificationView(halfMapModel);
		
		Logger logger = LoggerFactory.getLogger(MainClient.class);  
		
	    
		try {
    
			String gameMode = args[0];
			String baseUrl = args[1];
			String gameId = args[2];
			
			networkController = new NetworkController(baseUrl, gameId);
			controller = new GameController(gameMode, networkController ,gameProperties, halfMapModel);
			controller.playGame();
	
			
			
		} catch (Exception e) {
			logger.info("Error in MainClient: " + e.getMessage() );
			System.out.println("Error in MainClient: " + e.getMessage()  );
			e.printStackTrace();
		}

	}
}


