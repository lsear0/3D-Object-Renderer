package src;

import java.util.ArrayList;

public class Cube extends Mesh {
    
    public Cube() {
        // Points
        Point p1 = new Point(0, 0, 0);
        Point p2 = new Point(0, 0, 1);
        Point p3 = new Point(0, 1, 0);
        Point p4 = new Point(0, 1, 1);
        Point p5 = new Point(1, 0, 0);
        Point p6 = new Point(1, 0, 1);
        Point p7 = new Point(1, 1, 0);
        Point p8 = new Point(1, 1, 1);

        // Triangles
        list = new ArrayList<Triangle>();
        list.add(new Triangle(p1, p3, p7));
        list.add(new Triangle(p1, p7, p5));
        list.add(new Triangle(p2, p4, p3));
        list.add(new Triangle(p2, p3, p1));
        list.add(new Triangle(p6, p8, p4));
        list.add(new Triangle(p6, p4, p2));
        list.add(new Triangle(p5, p7, p8));
        list.add(new Triangle(p5, p8, p6));
        list.add(new Triangle(p1, p5, p6));
        list.add(new Triangle(p1, p6, p2));
        list.add(new Triangle(p3, p4, p8));
        list.add(new Triangle(p3, p8, p7));
    }
}
