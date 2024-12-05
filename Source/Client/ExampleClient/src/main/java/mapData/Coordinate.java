package mapData;

public class Coordinate {
public Coordinate(int x, int y) {
		super();
		this.x = x;
		this.y = y;
	}

public Coordinate() {}

private int x;
private int y;
public int getX() {
	return x;
}
public void setX(int x) {
	this.x = x;
}
public int getY() {
	return y;
}
public void setY(int y) {
	this.y = y;
}
public String getCoordinatesToString(){
	return "x is: " + x + " y is: " + y; 
}

@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Coordinate that = (Coordinate) o;
    return x == that.x && y == that.y;
}

@Override
public int hashCode() {
    return 42 * x + y;
}

}


