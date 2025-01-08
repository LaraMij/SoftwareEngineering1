package client.map;

import java.util.HashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.models.GameProperties;

public class MapSplitter {
	private int MY_MAP_START_X;
	private int MY_MAP_START_Y;
	private int MY_MAP_END_X;
	private int MY_MAP_END_Y;
	private int ENEMY_MAP_START_X;
	private int ENEMY_MAP_START_Y;
	private int ENEMY_MAP_END_X;
	private int ENEMY_MAP_END_Y;
	private int RECTANGLE_MAP_ROWS = 20;
	private int RECTANGLE_MAP_COLUMNS = 5;
	private int SQUARE_MAP_ROWS = 10;
	private int SQUARE_MAP_COLUMNS = 10;
	
	Set<Coordinate> myHalf = new HashSet<>();
	Set<Coordinate> enemyHalf = new HashSet<>();
	Set<Coordinate> allMapCoordinates = new HashSet<>();
	
	private boolean playerIsOnUpperSide = false;
	
	private Logger logger = LoggerFactory.getLogger(MapSplitter.class);
	//instead of just border have a list of whole halfmap coordinates and enemy
	
	//unit test
	public Set<Coordinate> getHalf(GameProperties properties, boolean isTreasureFound, boolean pathToEnemyCalculated){
		if(myHalf.isEmpty()) {
			setMyPlayersAndEnemyPlayersBorders(properties.getMyPlayerPosition(), properties.getCurrentMap());
			System.out.println("MY start x,y "+ this.MY_MAP_START_X +" "+this.MY_MAP_START_Y + "my end x,y "+this.MY_MAP_END_X+" "+this.MY_MAP_END_Y);
			for(Coordinate cord : properties.getCurrentMap().getClientMap().keySet()) {
				if(this.isWithinMyMapHalfBounds(cord)) {
					myHalf.add(cord);
					allMapCoordinates.add(cord);
				}else {
					allMapCoordinates.add(cord);
					enemyHalf.add(cord);
				}
			}
		}
		System.out.println("my half size "+myHalf.size());
		System.out.println("enemy size + "+enemyHalf.size());
        if(isTreasureFound && !pathToEnemyCalculated) {
        	return allMapCoordinates;
        	
        } else if(isTreasureFound && pathToEnemyCalculated) {
        	return enemyHalf;
        }
        
        return myHalf;
	}
	
	public EMapFormat getFormat(ClientMap map) {
		if(map.getRows() == SQUARE_MAP_ROWS && map.getColumns() == SQUARE_MAP_COLUMNS) {
			return EMapFormat.SQUARE;
		} else if(map.getRows() == RECTANGLE_MAP_ROWS && map.getColumns() == RECTANGLE_MAP_COLUMNS) {
			return EMapFormat.RECTANGLE;
		}
		throw new RuntimeException("INVALID MAP FORMAT");
	}
	
	private void setMyPlayersAndEnemyPlayersBorders(Coordinate myCoordinates, ClientMap fullMap) 
	{
		int myPlayersX= myCoordinates.getX();
		int myPlayersY = myCoordinates.getY();


		if(fullMap.getRows()==RECTANGLE_MAP_ROWS && fullMap.getColumns()==RECTANGLE_MAP_COLUMNS) 
		{
			this.MY_MAP_END_Y = 4;
			this.MY_MAP_START_Y = 0;
			this.ENEMY_MAP_END_Y = 4;
			this.ENEMY_MAP_START_Y = 0;

			if(myPlayersX<=9) {
				this.MY_MAP_START_X = 0;
				this.MY_MAP_END_X = 9; 
				this.ENEMY_MAP_START_X = 10;
				this.ENEMY_MAP_END_X = 19; 
				logger.info("I am on the left side");
			}else {
				this.MY_MAP_START_X = 10;
				this.MY_MAP_END_X = 19;
				this.ENEMY_MAP_START_X = 0;
				this.ENEMY_MAP_END_X = 9;
				logger.info("I am on the right side");
			}


		}else if(fullMap.getRows() == SQUARE_MAP_ROWS && fullMap.getColumns() == SQUARE_MAP_COLUMNS) 
		{
			this.MY_MAP_END_X = 9;
			this.MY_MAP_START_X = 0;
			this.ENEMY_MAP_START_X = 0;
			this.ENEMY_MAP_END_X = 9;
			if(myPlayersY<=4) 
			{
				this.MY_MAP_START_Y = 0;
				this.MY_MAP_END_Y = 4;
				this.ENEMY_MAP_START_Y = 5;
				this.ENEMY_MAP_END_Y = 9;
				logger.info("I am on the up side");
				playerIsOnUpperSide = true;
			}else 
			{
				this.MY_MAP_START_Y = 5;
				this.MY_MAP_END_Y = 9;
				this.ENEMY_MAP_START_Y = 0;
				this.ENEMY_MAP_END_Y = 4;
				logger.info("i am on the down side");
				playerIsOnUpperSide = false;
			}

		}else 
		{
			logger.error("this dimension for a map is not allowed");
		}
	}
	
	public boolean isWithinMyMapHalfBounds(Coordinate coord){
		return coord.getX() >= this.MY_MAP_START_X && coord.getX() <= this.MY_MAP_END_X && coord.getY() >= this.MY_MAP_START_Y
				&& coord.getY() <= this.MY_MAP_END_Y;
	}

	public int getENEMY_MAP_START_X() {
		return ENEMY_MAP_START_X;
	}

	public int getENEMY_MAP_START_Y() {
		return ENEMY_MAP_START_Y;
	}

	public int getENEMY_MAP_END_X() {
		return ENEMY_MAP_END_X;
	}

	public int getENEMY_MAP_END_Y() {
		return ENEMY_MAP_END_Y;
	}

	public boolean isPlayerIsOnUpperSide() {
		return playerIsOnUpperSide;
	}
	
}
