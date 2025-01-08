package client.views;

public enum FieldColor {
    GRASS("\u001B[42m"), 
    WATER("\u001B[44m"),  
    MOUNTAIN("\u001B[43m"), 
    RESET("\u001B[0m");  

    private final String color;

    FieldColor(String color) {
        this.color = color;
    }

    public String getColor() {
        return color;
    }
}
