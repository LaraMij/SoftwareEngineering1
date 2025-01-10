package client.exceptions.network;

import client.exceptions.BaseException;

public class NetworkException extends BaseException {
	
	private final static String BASE_MESSAGE = "A network error occured!";

	public NetworkException(String message) {
		super(message);
	}
	
	public NetworkException() {
		super(BASE_MESSAGE);
	}
	
}
