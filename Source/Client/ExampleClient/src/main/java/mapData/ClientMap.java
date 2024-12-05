package mapData;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClientMap {

	
	public ClientMap(Map<Coordinate,Field>clientMap,int rows,int columns) {
		
		super();
		this.setClientMap(clientMap);
		this.rows = rows;
		this.columns = columns;
	}
	public ClientMap() {
		// TODO Auto-generated constructor stub
	}
	private static Logger logger = LoggerFactory.getLogger(ClientMap.class);
	private Map<Coordinate,Field>clientMap= new HashMap<>();
	//private Map<EPlayerPosition,Coordinate>allPlayerPositionsOnClientMap = new HashMap<>();
	private int rows=0;
	private int columns=0;
	private int myHalfStartPointX;
	private int myHalfStartPointY;
	private int myHalfEndPointX;
	private int myHalfEndPointY;
	private int enemyYstart;
	private int enemyYend;
	private int enemyXstart;
	private int enemyXend;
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
			this.enemyYend = 4;
			this.enemyYstart = 0;
			
			if(myPlayersX<=9) {
				myHalfStartPointX = 0;
			    myHalfEndPointX = 9; 
				this.enemyXstart = 10;
			    this.enemyXend = 19; 
			    logger.info("I am on the left side");
			}else {
				myHalfStartPointX = 10;
			    myHalfEndPointX = 19;
				this.enemyXstart = 0;
			    this.enemyXend = 9;
			    logger.info("I am on the right side");
			}
			
		}else if(rows==10 && columns==10) {
			this.myHalfEndPointX = 9;
			this.myHalfStartPointX = 0;
			this.enemyXstart = 0;
		    this.enemyXend = 9;
			if(myPlayersY<=4) {
				this.myHalfStartPointY = 0;
				this.myHalfEndPointY = 4;
				this.enemyYstart = 5;
				this.enemyYend = 9;
				logger.info("I am on the up side");
			}else {
				this.myHalfStartPointY = 5;
				this.myHalfEndPointY = 9;
				this.enemyYstart = 0;
				this.enemyYend = 4;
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
	                displayThisInfo(field);
	                System.out.print("  ");
	            }
	        }
	        System.out.println();
	    }
	}
	
	public void displayThisInfo(Field field) {
		String displayedString = "";
		switch(field.getTerrain()) {
		case GRASS:
			displayedString="G";
			break;
		case WATER:
			displayedString="W";
			break;
		case MOUNTAIN:
			displayedString="M";
			break;
		default:
			break;	
		}
		
		switch(field.getPlayerPosition()) {
		case MY_PLAYER:
			displayedString="L";
			break;
		case ENEMY:
			displayedString="E";
		    break;
		default:
			break;		    
		}
		switch(field.getTreasureState()) {
		case MY_TREASURE:
			displayedString="T";
			break;
		default:
			break;
		}
		
		switch(field.getFortPosition()) {
		case MY_FORT:
			displayedString="F";
		    break;
		case ENEMY_FORT:
			displayedString="A-ENEMY-FOUND";
			break;
		default:
			break;
		}
		
		System.out.print(displayedString);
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

	public int getEnemyYstart() {
		return enemyYstart;
	}

	public int getEnemyYend() {
		return enemyYend;
	}

	public int getEnemyXstart() {
		return enemyXstart;
	}

	public int getEnemyXend() {
		return enemyXend;
	}
	
	public Optional<Coordinate> getTreasurePosition() {
		for(Map.Entry<Coordinate, Field> entry : clientMap.entrySet()) {
			if(entry.getValue().isTreasureHere()) {
				return Optional.of(entry.getKey());
			}
		}
		return Optional.empty();
	}
	
	public Optional<Coordinate> getEnemyCastlePosition() {
		for(Map.Entry<Coordinate, Field> entry : clientMap.entrySet()) {
			if(entry.getValue().isEnemyCastleHere()) {
				return Optional.of(entry.getKey());
			}
		}
		return Optional.empty();
	}
}
