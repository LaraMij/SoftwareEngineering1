package client.map;

public enum EField {
	GRASS(1),
	MOUNTAIN(200),
	WATER(200000000);
	
	private int weight;

    EField(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }
    
    public void increaseWeight(int weightToAdd) {
    	this.weight = weight + weightToAdd;
    }
}
