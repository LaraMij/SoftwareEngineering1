package mapData;

import java.security.KeyStore.Entry;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import halfMapGeneration.MapValidator;

public class ClientMap {
	/*
	public ClientMap(Map<Coordinate, Field> clientMap,int rows,int columns,Map<EPlayerPosition,Coordinate>allPositions) {
		super();
		this.setClientMap(clientMap);
		this.rows = rows;
		this.columns = columns;
		this.setAllPlayerPositionsOnClientMap(allPositions);
		printMap();
	//	if(clientMap.isEmpty()) {
			//add exception
		//} 
	} */
	
	public ClientMap(Map<Coordinate,Field>clientMap,int rows,int columns) {
		
		super();
		this.setClientMap(clientMap);
		this.rows = rows;
		this.columns = columns;
		printMap();
	}
	private static Logger logger = LoggerFactory.getLogger(ClientMap.class);
	private Map<Coordinate,Field>clientMap= new HashMap<>();
	private Map<EPlayerPosition,Coordinate>allPlayerPositionsOnClientMap = new HashMap<>();
	private int rows=0;
	private int columns=0;
	private int myHalfStartPointX;
	private int myHalfStartPointY;
	private int myHalfEndPointX;
	private int myHalfEndPointY;
	private Random random = new Random();
	
	public Coordinate myPosition() {
		Coordinate myPosition = null;
		for(Map.Entry<Coordinate, Field> entry : clientMap.entrySet()) {
			Field field = entry.getValue();
			if(field.getPlayerPosition() == EPlayerPosition.MY_PLAYER || field.getPlayerPosition() == EPlayerPosition.BOTH_PLAYERS) {
			    myPosition = new Coordinate(entry.getKey().getX(),entry.getKey().getY());
			}
		}
		if(myPosition == null) {
			logger.error("my position was not found in clientmap");
		}
		return myPosition;
	}
	
	//can only be called after determineMyHalfOfFullMap
	
	public Coordinate randomCoordinateInMyHalf() {
        int x = random.nextInt(myHalfEndPointX);
        int y = random.nextInt(myHalfEndPointY);
        Coordinate coord = new Coordinate(x, y);
        
        return coord;
	}
	
	public void determineMyHalfOfFullMap(Coordinate myCoordinates) {
		int myPlayersX= myCoordinates.getX();
		int myPlayersY = myCoordinates.getY();
	
		
		if(rows==20 && columns==5) {
			this.myHalfEndPointY = 4;
			this.myHalfStartPointY = 0;
			
			if(myPlayersX<=9) {
				myHalfStartPointX = 0;
			    myHalfEndPointX = 9; 
			    logger.info("I am on the left side");
			}else {
				myHalfStartPointX = 10;
			    myHalfEndPointX = 19;
			    logger.info("I am on the right side");
			}
			
		}else if(rows==10 && columns==10) {
			this.myHalfEndPointX = 9;
			this.myHalfStartPointX = 0;
			if(myPlayersY<=4) {
				this.myHalfStartPointY = 0;
				this.myHalfEndPointY = 4;
				logger.info("I am on the up side");
			}else {
				this.myHalfStartPointY = 5;
				this.myHalfEndPointY = 9;
				logger.info("i am on the down side");
			}
			
		}else {
			logger.error("this dimension for a map is not allowed");
		}
	}
	
	public void printMap() {
	    for (int y = 0; y < columns; y++) {  
	        for (int x = 0; x < rows; x++) { 
	            Coordinate coord = new Coordinate(x, y);
	            Field field = clientMap.get(coord);
	            if (field == null) {
	                System.out.print("EMPTY "); 
	            } else {
	                EField terrain = field.getTerrain();
	                System.out.print(terrain + " ");
	            }
	        }
	        System.out.println();
	    }
	}
	public Map<Coordinate,Field> getClientMap() {
		return clientMap;
	}
	public void setClientMap(Map<Coordinate, Field> clientMap2) {
		this.clientMap = clientMap2;
	}

	public int getMyHalfStartPointX() {
		return myHalfStartPointX;
	}

	public int getMyHalfStartPointY() {
		return myHalfStartPointY;
	}

	public int getMyHalfEndPointX() {
		return myHalfEndPointX;
	}

	public int getMyHalfEndPointY() {
		return myHalfEndPointY;
	}
}
