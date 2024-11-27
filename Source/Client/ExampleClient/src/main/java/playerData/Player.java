package playerData;

public class Player {
public Player(String firstName, String lastName, String uaccountName) {
		super();
		this.firstName = firstName;
		this.lastName = lastName;
		this.uaccountName = uaccountName;
	}

private String firstName;
private String lastName;
private String uaccountName;
private EPlayerState myState;
private boolean foundTreasure;
private String playerID;


public String getPlayerID() {
	return playerID;
}

public void setPlayerID(String playerID) {
	this.playerID = playerID;
}

public boolean isFoundTreasure() {
	return foundTreasure;
}

public void setFoundTreasure(boolean foundTreasure) {
	this.foundTreasure = foundTreasure;
}

public EPlayerState getMyState() {
	return myState;
}

public void setMyState(EPlayerState myState) {
	this.myState = myState;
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
