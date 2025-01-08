package client.player;

public class Player {
	
	private String firstName;
	private String lastName;
	private String uaccountName;

	public Player(String firstName, String lastName, String uaccountName) {
		super();
		this.firstName = firstName;
		this.lastName = lastName;
		this.uaccountName = uaccountName;
	}
	
	public String getFirstName() {
		return this.firstName;
	}
	public String getLastName() {
		return this.lastName;
	}
	public String getUaccount() {
	 return this.uaccountName;
	}
}
