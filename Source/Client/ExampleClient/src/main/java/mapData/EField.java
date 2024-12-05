package mapData;

public enum EField {
	GRASS(1),
	MOUNTAIN(700),
	WATER(200000);
	
	private final int weight;

    EField(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }
}
