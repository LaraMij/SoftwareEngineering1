package controllerData;

import mapData.ClientMap;

public class MapController {
    private ClientMap currentMap;
	public void updateMapFromServer(ClientMap newMap) {
		this.currentMap = newMap;
	}
}
