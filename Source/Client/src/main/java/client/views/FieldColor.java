package client.views;

public enum FieldColor {
    GRASS("\u001B[42m"),  //green
    WATER("\u001B[44m"),  //blue
    MOUNTAIN("\u001B[43m"), //yellow
    ENEMY_CASTLE_FOUND("\u001B[45m"), //purple
    RESET("\u001B[0m");  

    private final String color;

    FieldColor(String color) {
        this.color = color;
    }

    public String getColor() {
        return color;
    }
}
