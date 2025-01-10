package client.notifications;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Notification {
	private List<Throwable> errors = new ArrayList<>();

	public void addError(String info, Exception e) {
		errors.add(new Error(info, e));
	}

	public boolean hasError() {
		return !errors.isEmpty();
	}
 
	public String errorInformation() {
		return errors.stream()
		.map(eachError -> eachError.getMessage())
		.collect(Collectors.joining(", "));
		}

}
