package src;

import java.awt.Color;
import java.util.ArrayList;

public class Cube extends Mesh {
    
    public Cube(float scale) {
        // Points
        Point p1 = new Point(-0.5f, -0.5f, -0.5f); // Left bottom front
        Point p2 = new Point(-0.5f, -0.5f, 0.5f); // Left bottom back
        Point p3 = new Point(-0.5f, 0.5f, -0.5f); // Left top front
        Point p4 = new Point(-0.5f, 0.5f, 0.5f); // Left top back
        
        Point p5 = new Point(0.5f, -0.5f, -0.5f); // Right bottom front
        Point p6 = new Point(0.5f, -0.5f, 0.5f); // Right bottom back
        Point p7 = new Point(0.5f, 0.5f, -0.5f); // Right top front
        Point p8 = new Point(0.5f, 0.5f, 0.5f); // Right top back

        // Scale points
        for (Point p : new Point[]{p1, p2, p3, p4, p5, p6, p7, p8}) {
            p.multiply(scale, scale, scale, 1.0f);
        }


        // Triangles
        list = new ArrayList<Triangle>();

        // Points are assigned in clockwise order
        list.add(new Triangle(p1, p3, p7, Color.white)); // Front face upper-left
        list.add(new Triangle(p1, p7, p5, Color.white)); // Front face lower-right

        list.add(new Triangle(p2, p4, p3, Color.white)); // Left face upper-left
        list.add(new Triangle(p2, p3, p1, Color.white)); // Left face lower-right

        list.add(new Triangle(p6, p8, p4, Color.white)); // Back face upper-left
        list.add(new Triangle(p6, p4, p2, Color.white)); // Back face lower-right

        list.add(new Triangle(p5, p7, p8, Color.white)); // Right face upper-left
        list.add(new Triangle(p5, p8, p6, Color.white)); // Right face lower-right

        list.add(new Triangle(p1, p5, p6, Color.white)); // Bottom face upper-left
        list.add(new Triangle(p1, p6, p2, Color.white)); // Bottom face lower-right

        list.add(new Triangle(p3, p4, p8, Color.white)); // Top face upper-left
        list.add(new Triangle(p3, p8, p7, Color.white)); // Top face lower-right
    }
}
