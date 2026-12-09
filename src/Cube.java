package src;

import java.util.ArrayList;

public class Cube extends Mesh {
    
    public Cube() {
        // Points
        Point p1 = new Point(0, 0, 0); // Left bottom front
        Point p2 = new Point(0, 0, 1); // Left bottom back
        Point p3 = new Point(0, 1, 0); // Left top front
        Point p4 = new Point(0, 1, 1); // Left top back
        
        Point p5 = new Point(1, 0, 0); // Right bottom front
        Point p6 = new Point(1, 0, 1); // Right bottom back
        Point p7 = new Point(1, 1, 0); // Right top front
        Point p8 = new Point(1, 1, 1); // Right top back


        // Triangles
        list = new ArrayList<Triangle>();

        // Points are assigned in clockwise order
        list.add(new Triangle(p1, p3, p7)); // Front face upper-left
        list.add(new Triangle(p1, p7, p5)); // Front face lower-right

        list.add(new Triangle(p2, p4, p3)); // Left face upper-left
        list.add(new Triangle(p2, p3, p1)); // Left face lower-right

        list.add(new Triangle(p6, p8, p4)); // Back face upper-left
        list.add(new Triangle(p6, p4, p2)); // Back face lower-right

        list.add(new Triangle(p5, p7, p8)); // Right face upper-left
        list.add(new Triangle(p5, p8, p6)); // Right face lower-right

        list.add(new Triangle(p1, p5, p6)); // Bottom face upper-left
        list.add(new Triangle(p1, p6, p2)); // Bottom face lower-right

        list.add(new Triangle(p3, p4, p8)); // Top face upper-left
        list.add(new Triangle(p3, p8, p7)); // Top face lower-right
    }
}
