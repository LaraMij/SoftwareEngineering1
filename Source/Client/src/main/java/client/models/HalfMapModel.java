package client.models;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Map;

import client.halfMap.HalfMapGenerator;
import client.halfMap.MapValidator;
import client.map.Coordinate;
import client.map.Field;
import client.notifications.Notification;

public class HalfMapModel {	
	private final HalfMapGenerator halfMap = new HalfMapGenerator();
	private final MapValidator validator = new MapValidator();
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);	
	
	
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }

	
	public Map<Coordinate,Field> createNewHalfMap(){
		Notification notification = new Notification();
		
	    Map<Coordinate,Field>newHalfMap = halfMap.generateMap();
	    notification = validator.isMapValid(newHalfMap);
	    
		while(notification.hasError()) {
			System.out.println(notification.errorInformation());
			support.firePropertyChange("invalidHalfMapNotifications", null, notification);
			newHalfMap = halfMap.generateMap();
			notification = validator.isMapValid(newHalfMap);
		}
	    support.firePropertyChange("halfMapCreated", null, newHalfMap); 
	    return newHalfMap;
	}
}
