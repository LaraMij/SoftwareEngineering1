package client.views;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import client.models.HalfMapModel;
import client.notifications.Notification;

public class CLINotificationView implements PropertyChangeListener {
	private final HalfMapModel halfMapModel;

	public CLINotificationView(HalfMapModel halfMapModel) {
		// TODO Auto-generated constructor stub
		this.halfMapModel = halfMapModel;
		this.halfMapModel.addPropertyChangeListener(this);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if ("invalidHalfMapNotifications".equals(evt.getPropertyName())) {
			Notification notification = (Notification) evt.getNewValue();
			System.out.println(notification.errorInformation() + "in property changed view");
			System.out.print(this.displayNotifications(notification));
		}
	}

	public String displayNotifications(Notification notification) {
		return notification.errorInformation();
	}

} 
