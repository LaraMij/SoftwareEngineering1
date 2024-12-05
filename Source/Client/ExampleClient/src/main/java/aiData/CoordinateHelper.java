package aiData;

import java.util.List;

import mapData.Coordinate;

public class CoordinateHelper {

    public List<Coordinate> getNeighbors(Coordinate coord) {
        int x = coord.getX();
        int y = coord.getY();
        return List.of(
                new Coordinate(x - 1, y), new Coordinate(x + 1, y),
                new Coordinate(x, y - 1), new Coordinate(x, y + 1),
                new Coordinate(x+1,y-1), new Coordinate (x-1,y-1),
                new Coordinate(x-1,y+1), new Coordinate(x+1,y+1)
        );
    }
    
}
