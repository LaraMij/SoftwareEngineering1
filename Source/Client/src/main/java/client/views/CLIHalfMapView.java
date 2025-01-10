package client.views;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Map;

import client.map.Coordinate;
import client.map.Field;
import client.models.HalfMapModel;

public class CLIHalfMapView implements PropertyChangeListener {
	
	HalfMapModel mapController;
	 
	private final MapPrinter mapPrinter = new MapPrinter();

    public CLIHalfMapView(HalfMapModel mapController) {
		// TODO Auto-generated constructor stub
		this.mapController = mapController;
		mapController.addPropertyChangeListener(this);
	}

	@Override
    public void propertyChange(PropertyChangeEvent evt) {
        if ("halfMapCreated".equals(evt.getPropertyName())) {
            Map<Coordinate, Field> halfMap = (Map<Coordinate, Field>) evt.getNewValue();
            displayHalfMap(halfMap);  
        }
    }

    public void displayHalfMap(Map<Coordinate, Field> halfMap) {
      String halfMapToPrint= mapPrinter.printHalfMap(halfMap);
      System.out.print(halfMapToPrint);
    }

}
