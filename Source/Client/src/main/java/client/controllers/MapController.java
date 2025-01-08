package client.controllers;

import java.util.Map;

import client.halfMap.GeneratedHalfMap;
import client.map.Coordinate;
import client.map.Field;

public class MapController {
	
	private GeneratedHalfMap halfMap = new GeneratedHalfMap();
	
	public Map<Coordinate,Field> createNewHalfMap(){
		return halfMap.generateValidMap();
	}
}
