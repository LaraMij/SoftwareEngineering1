package path;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

import client.map.ClientMap;
import client.map.Coordinate;
import client.map.EField;
import client.map.EFortPosition;
import client.map.EPlayerPosition;
import client.map.ETreasure;
import client.map.Field;
import client.movement.PathFinder;
import io.netty.handler.codec.http.HttpContentEncoder.Result;

public class PathFindingTest {
	PathFinder p = new PathFinder();
	
	private Map<Coordinate,Field>map=new HashMap<>();
	Set<Coordinate>visited = new HashSet<>();
	Set<Coordinate>mapCoord = new HashSet<>();
	Random random = new Random();
	Coordinate me = new Coordinate(0,0);
	Coordinate trasure = new Coordinate(4,1);

	
    private void createGrassMap() {
    	for(int myRows=0; myRows<10;myRows++) {
    		for(int myColumns=0;myColumns<5;myColumns++) {
    			Coordinate cord= new Coordinate(myRows,myColumns);
    			//Field(ETerrain terrain, EFortPosition fortPosition, ETreasureState treasureState, EPlayerPosition playerPosition)
    			Field field = new Field(EField.GRASS,EFortPosition.NO_FORT,ETreasure.NO_TREASURE,EPlayerPosition.NO_PLAYER);
    			map.put(cord,field);
    		}
    	}
    	Coordinate me = new Coordinate(0,0);
    	Field fieldM = new Field(EField.GRASS,EFortPosition.NO_FORT,ETreasure.NO_TREASURE,EPlayerPosition.MY_PLAYER);
    	map.put(me,fieldM);
        Coordinate trasure = new Coordinate(4,1);
    	Field fieldT = new Field(EField.GRASS,EFortPosition.NO_FORT,ETreasure.MY_TREASURE,EPlayerPosition.NO_PLAYER);
    	map.put(trasure,fieldT);
    	Coordinate first= new Coordinate(2,0);
    	Coordinate s= new Coordinate(1,1);
    	Coordinate t= new Coordinate(2,2);
    	Coordinate f= new Coordinate(3,1);
    	Field field = new Field(EField.MOUNTAIN,EFortPosition.NO_FORT,ETreasure.NO_TREASURE,EPlayerPosition.NO_PLAYER);
    	map.put(first, field);
    	map.put(s, field);
    	map.put(t, field);
    	map.put(f, field);
    }
    
    public void fillMapCoord() {
    	for(int myRows=0; myRows<10;myRows++) {
    		for(int myColumns=0;myColumns<5;myColumns++) {
    			Coordinate cord= new Coordinate(myRows,myColumns);
    			mapCoord.add(cord);
    		}
    	}
    }
    
	@Test
	public void checkIfCanFindTreasure() {
		createGrassMap();
    	ClientMap cmap = new ClientMap();
//    	cmap.setClientMap(map);
		fillMapCoord();
		List<Coordinate>restult = p.calculateShortestPath(cmap, me, trasure, mapCoord , visited);
		assertTrue(restult.getLast().equals(trasure));
	}
	
}