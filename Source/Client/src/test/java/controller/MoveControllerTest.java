package controller;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.EnumSet;

import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import client.controllers.MoveController;
import client.map.ClientMap;
import client.map.Coordinate;
import client.models.GameProperties;
import client.movement.EPlayerMove;
import client.movement.GoalFinder;
import client.movement.PathFinder;
import client.player.EPlayerState;
import map.MapSplitterTest;

public class MoveControllerTest {
	
	@Mock
	private GameProperties mockGameProporties;
	
	private ClientMap clientMap = MapSplitterTest.createCustomMap();
	
	private MoveController moveController;
	
	@BeforeEach
	public void setUp() {
		MockitoAnnotations.openMocks(this);
		
		GoalFinder goalFinder = new GoalFinder();
		PathFinder pathFinder = new PathFinder();
		moveController = new MoveController(goalFinder, pathFinder);
		
		when(mockGameProporties.getCurrentMap()).thenReturn(clientMap);
		when(mockGameProporties.getMyPlayerPosition()).thenReturn(new Coordinate(0,0));
		when(mockGameProporties.isTreasureFound()).thenReturn(false);
		when(mockGameProporties.getCurrentPlayerState()).thenReturn(EPlayerState.ACT);
		mockGameProporties.setCurrentMap(clientMap);

	}
	
	@Test
	public void testNextMove() {
		setUp();
		EPlayerMove nextMove = moveController.nextMove(mockGameProporties);
		assertNotNull(nextMove);
		assertTrue(EnumSet.of(EPlayerMove.UP, EPlayerMove.DOWN, EPlayerMove.LEFT, EPlayerMove.RIGHT).contains(nextMove));

	}
	
	@Test
	public void testNextMoveIsTreasureNotFound() {
		setUp();
		EPlayerMove nextMove = moveController.nextMove(mockGameProporties);
		
		assertNotNull(nextMove);
		assertTrue(EnumSet.of(EPlayerMove.UP, EPlayerMove.DOWN, EPlayerMove.LEFT, EPlayerMove.RIGHT).contains(nextMove));
		assertTrue(mockGameProporties.isTreasureFound() == false);
	}
	
	@Test
	public void testNextMoveIsTreasureFound() {
		setUp();
		when(mockGameProporties.isTreasureFound()).thenReturn(true);
		assertTrue(mockGameProporties.isTreasureFound() == true);
	}
}
