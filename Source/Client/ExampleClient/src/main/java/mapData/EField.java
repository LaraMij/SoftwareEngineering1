package mapData;

public enum EField {
	GRASS(1),
	MOUNTAIN(10),
	WATER(20000);
	
	private final int weight;

    EField(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }
}
