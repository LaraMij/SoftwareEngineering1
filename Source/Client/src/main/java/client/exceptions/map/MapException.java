package client.exceptions.map;

import client.exceptions.BaseException;

public class MapException extends BaseException {
	
	private final static String MAP_BASE_MESSAGE = "this exception is related to the map";

	public MapException(String message) {
		super(message);
	}
	
	public MapException() {
		super(MAP_BASE_MESSAGE);
	}

}
