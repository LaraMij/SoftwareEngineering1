package client.map;

public class Field {
	
	private EField terrain;
	private EFortPosition fortPosition;
	private ETreasure treasureState;
	private EPlayerPosition playerPosition;
	private boolean isCastleSet;

	public Field(EField terrain, EFortPosition fortPosition, ETreasure treasureState, EPlayerPosition playerPosition) {
		this.terrain = terrain;
		this.fortPosition = fortPosition;
		this.treasureState = treasureState;
		this.playerPosition = playerPosition;
		this.isCastleSet = false;
	}

	public EPlayerPosition getPlayerPosition() {
		return playerPosition;
	}
	public void setPlayerPosition(EPlayerPosition playerPosition) {
		this.playerPosition = playerPosition;
	}
	public ETreasure getTreasureState() {
		return treasureState;
	}
	public void setTreasureState(ETreasure treasureState) {
		this.treasureState = treasureState;
	}

	public boolean isTreasureHere() {
		return (this.treasureState.equals(ETreasure.MY_TREASURE));
	}

	public boolean isEnemyCastleHere() {
		return (this.fortPosition.equals(EFortPosition.ENEMY_FORT));
	}
	public EFortPosition getFortPosition() {
		return fortPosition;
	}
	public void setFortPosition(EFortPosition fortPosition) {
		this.fortPosition = fortPosition;
	}
	public EField getTerrain() {
		return terrain;
	}
	public void setTerrain(EField terrain) {
		this.terrain = terrain;
	}

	public void setCastle() {
		this.isCastleSet = true;
	}

	public boolean isCastleSet() {
		return this.isCastleSet;
	}
}
