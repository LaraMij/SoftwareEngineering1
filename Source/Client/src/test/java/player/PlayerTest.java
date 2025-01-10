package player;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import client.player.Player;

class PlayerTest {
	
	private Player player;
	
    @BeforeEach
    void setUp() {
    	player = new Player("TestName","TestSurname","TestAccount");
    }

	@Test
	void getPlayerName() {
		String firstName = player.getFirstName();
		assertTrue(!firstName.isEmpty(),"First name can't be empty");
	}
	
	@Test
	void getPlayerSurname() {
		String lastName = player.getLastName();
		assertTrue(!lastName.isEmpty(),"Surname can't be empty");
	}
	
	@Test
	void getPlayerUAccount() {
		String uaccount = player.getUaccount();
		assertTrue(!uaccount.isEmpty(),"uaccount can't be empty");
	}

}