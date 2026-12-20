package src;

import java.awt.*;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;

public class App extends Canvas implements Runnable {
    // Higher pixel scale = more pixelated
    private final int pixelScale = 1;

    // How fast the cube rotates
    private final float rotationSpeed = 3.0f;

    // The side length of the cube
    private final float scale = 1.0f;

    // Cube
    private final Cube cube = new Cube(scale);
    private final List<Triangle> list = cube.getTriangles();

    // Matrix operator
    private final MatrixOperator op = new MatrixOperator();

    // Window dimensions
    private final int windowWidth = 600;
    private final int windowHeight = 400;

    // Rendering dimensions (scaled up to fill the entire window)
    private final int renderWidth = windowWidth / pixelScale;
    private final int renderHeight = windowHeight / pixelScale;

    // Image
    private final BufferedImage frame = new BufferedImage(renderWidth, renderHeight, BufferedImage.TYPE_INT_RGB);

    // Color buffer
    private final int[] pixels = ((DataBufferInt) frame.getRaster().getDataBuffer()).getData();

    // Render distance, field of view, and aspect ratio
    private final float near = 0.1f;
    private final float far = 1000.0f;
    private final float fov = 90.0f;
    private final float fovRadians = 1.0f / (float) Math.tan(fov * 0.5f / 180.0f * Math.PI);
    private final float aspectRatio = (float) renderHeight / (float) renderWidth;

    // Projection matrix
    private final Matrix projectionMatrix = new Matrix(4, 4);

    // Rotation matrices
    private final Matrix zRotation = new Matrix(4, 4);
    private final Matrix xRotation = new Matrix(4, 4);

    public App() {
        // Initialize projection matrix
        projectionMatrix.set(0, 0, aspectRatio * fovRadians);
        projectionMatrix.set(1, 1, fovRadians);
        projectionMatrix.set(2, 2, far / (far - near));
        projectionMatrix.set(2, 3, (-far * near) / (far - near));
        projectionMatrix.set(3, 2, 1.0f);
        projectionMatrix.set(3, 3, 0.0f);

        // Hidden surface removal demo
        Cube smallCube = new Cube(scale * 0.5f);
        list.addAll(smallCube.getTriangles());

        setPreferredSize(new Dimension(windowWidth, windowHeight));
    }

    private void start() {
        new Thread(this).start();
    }

    @Override
    public void run() {
        // Finish drawing the next frame before displaying it (so the animation doesn't flicker)
        createBufferStrategy(2);
        BufferStrategy bs = getBufferStrategy();
        
        // Used for object rotation
        float timeInSeconds;

        while (true) {
            // Update elapsed time
            timeInSeconds = System.nanoTime() / (float) 1_000_000_000;

            // Reset colors
            java.util.Arrays.fill(pixels, Color.black.getRGB());

            // Render one frame
            renderScene(timeInSeconds);

            // Draw frame on canvas
            Graphics2D graphics = (Graphics2D) bs.getDrawGraphics();
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            graphics.drawImage(frame, 0, 0, getWidth(), getHeight(), null);
            graphics.dispose();
            bs.show();
        }
    }

    private void renderScene(float elapsedTime) {
        float theta = elapsedTime * rotationSpeed;

        // Initialize z rotation matrix
        zRotation.set(0, 0, (float) Math.cos(theta));
        zRotation.set(1, 0, (float) Math.sin(theta));
        zRotation.set(0, 1, (float) -Math.sin(theta));
        zRotation.set(1, 1, (float) Math.cos(theta));
        zRotation.set(2, 2, 1.0f);
        zRotation.set(3, 3, 1.0f);

        // Initialize x rotation matrix
        xRotation.set(0, 0, 1.0f);
        xRotation.set(1, 1, (float) Math.cos(theta* 0.5f));
        xRotation.set(2, 1, (float) Math.sin(theta * 0.5f));
        xRotation.set(1, 2, (float) -Math.sin(theta * 0.5f));
        xRotation.set(2, 2, (float) Math.cos(theta * 0.5f));
        xRotation.set(3, 3, 1.0f);

        // Store projected triangles for Warnock's algorithm
        List<Triangle> projectedTriangles = new ArrayList<>();

        for (Triangle triangle : list) {

            // Rotation
            Triangle rotatedTriangle = new Triangle(
                triangle.copyPoint(triangle.getP1()), 
                triangle.copyPoint(triangle.getP2()), 
                triangle.copyPoint(triangle.getP3())
            );

            for (Point p : rotatedTriangle.getPoints()) {
                // z-axis
                Matrix rotatedPoint_zAxis = op.strassenMultiply(p, zRotation);
                p.setX(rotatedPoint_zAxis.get(0, 0));
                p.setY(rotatedPoint_zAxis.get(1, 0));
                p.setZ(rotatedPoint_zAxis.get(2, 0));
                p.setW(rotatedPoint_zAxis.get(3, 0));

                // x-axis
                Matrix rotatedPoint_xAxis = op.strassenMultiply(p, xRotation);
                p.setX(rotatedPoint_xAxis.get(0, 0));
                p.setY(rotatedPoint_xAxis.get(1, 0));
                p.setZ(rotatedPoint_xAxis.get(2, 0));
                p.setW(rotatedPoint_xAxis.get(3, 0));
            }


            // Translation (away from the camera)
            Triangle translatedTriangle = new Triangle(
                rotatedTriangle.copyPoint(rotatedTriangle.getP1()), 
                rotatedTriangle.copyPoint(rotatedTriangle.getP2()), 
                rotatedTriangle.copyPoint(rotatedTriangle.getP3())
            );

            for (Point p : translatedTriangle.getPoints()) {
                p.add(0.0f, 0.0f, 2.0f, 0.0f);
            }


            // Intra-mesh hidden surface removal
            Point line1 = new Point(
                translatedTriangle.getP2().getX() - translatedTriangle.getP1().getX(),
                translatedTriangle.getP2().getY() - translatedTriangle.getP1().getY(),
                translatedTriangle.getP2().getZ() - translatedTriangle.getP1().getZ()
            );

            Point line2 = new Point(
                translatedTriangle.getP3().getX() - translatedTriangle.getP1().getX(),
                translatedTriangle.getP3().getY() - translatedTriangle.getP1().getY(),
                translatedTriangle.getP3().getZ() - translatedTriangle.getP1().getZ()
            );

            Point normal = new Point(
                line1.getY() * line2.getZ() - line1.getZ() * line2.getY(),
                line1.getZ() * line2.getX() - line1.getX() * line2.getZ(),
                line1.getX() * line2.getY() - line1.getY() * line2.getX()
            );

            float l1 = (float) Math.sqrt(
                normal.getX() * normal.getX() + 
                normal.getY() * normal.getY() + 
                normal.getZ() * normal.getZ()
            );

            normal.divide(l1, l1, l1, 1.0f);


            // Draw triangle on screen
            if (normal.getX() * translatedTriangle.getP1().getX() + 
                normal.getY() * translatedTriangle.getP1().getY() + 
                normal.getZ() * translatedTriangle.getP1().getZ() < 0.0f)
            {

                // Shading
                Point light = new Point(0.0f, 0.0f, -1.0f); // light direction (shading)

                float l2 = (float) Math.sqrt(
                    light.getX() * light.getX() + 
                    light.getY() * light.getY() + 
                    light.getZ() * light.getZ()
                );

                light.divide(l2, l2, l2, 1.0f);

                float dotProduct = normal.getX() * light.getX() + 
                                    normal.getY() * light.getY() + 
                                    normal.getZ() * light.getZ();

                Color color = shadeTriangle(dotProduct);


                // Projection
                Triangle projectedTriangle = new Triangle(
                    translatedTriangle.copyPoint(translatedTriangle.getP1()), 
                    translatedTriangle.copyPoint(translatedTriangle.getP2()), 
                    translatedTriangle.copyPoint(translatedTriangle.getP3())
                );

                for (Point p : projectedTriangle.getPoints()) {
                    Matrix projectedPoint = op.strassenMultiply(p, projectionMatrix);
                    p.setX(projectedPoint.get(0, 0));
                    p.setY(projectedPoint.get(1, 0));
                    p.setZ(projectedPoint.get(2, 0));
                    p.setW(projectedPoint.get(3, 0));

                    // Divide by w (to create the illusion of depth)
                    float w = p.getW();
                    p.divide(w, w, w, 1.0f);

                    // Shift into view
                    p.add(1.0f, 1.0f, 0.0f, 0.0f);

                    // Scale into view
                    p.multiply(0.5f * (float) renderWidth, 0.5f * (float) renderHeight, 1.0f, 1.0f);
                }

                projectedTriangle.setColor(color);
                projectedTriangles.add(projectedTriangle);

                // fillTriangle(projectedTriangle, projectedTriangle.getColor(), 0, 0, renderWidth, renderHeight);
            }
        }

        // Hidden surface removal
        warnockHSR(0, 0, renderWidth, renderHeight, projectedTriangles);
    }

    // Colors in a triangle on screen
    private void fillTriangle(Triangle t, Color color, 
                                int minX, int minY, int maxX, int maxY) {
        Point p1 = t.getP1();
        Point p2 = t.getP2();
        Point p3 = t.getP3();

        int triangleMinX = (int) Math.min(p1.getX(), Math.min(p2.getX(), p3.getX()));
        int triangleMaxX = (int) Math.max(p1.getX(), Math.max(p2.getX(), p3.getX())) + 1;
        int triangleMinY = (int) Math.min(p1.getY(), Math.min(p2.getY(), p3.getY()));
        int triangleMaxY = (int) Math.max(p1.getY(), Math.max(p2.getY(), p3.getY())) + 1;

        // Clamp values so they aren't out of bounds
        triangleMinX = Math.max(triangleMinX, minX);
        triangleMaxX = Math.min(triangleMaxX, maxX - 1);
        triangleMinY = Math.max(triangleMinY, minY);
        triangleMaxY = Math.min(triangleMaxY, maxY - 1);

        for (int i = triangleMinY; i <= triangleMaxY; i++) {
            for (int j = triangleMinX; j <= triangleMaxX; j++) {
                if (isInTriangle(j + 0.5f, i + 0.5f, t)) {
                    pixels[i * renderWidth + j] = color.getRGB();
                }
            }
        }
    }

    // Used to tell if a point (x, y) is located inside a triangle
    private boolean isInTriangle(float x, float y, Triangle t) {
        float s1 = edgeFunction(t.getP1(), t.getP2(), x, y);
        float s2 = edgeFunction(t.getP2(), t.getP3(), x, y);
        float s3 = edgeFunction(t.getP3(), t.getP1(), x, y);
        
        return (s1 >= 0.0f && s2 >= 0.0f && s3 >= 0.0f) || 
                (s1 <= 0.0f && s2 <= 0.0f && s3 <= 0.0f);
    }

    // Used to tell which side of a line a point is on
    private float edgeFunction(Point a, Point b, float px, float py) {
        return (px - a.getX()) * (b.getY() - a.getY()) - 
                (py - a.getY()) * (b.getX() - a.getX());
    }

    private Color shadeTriangle(float dotProduct) {
        int rgb = (int) (dotProduct * 255.0f);
        rgb = Math.clamp(rgb, 0, 255);
        return new Color(rgb, rgb, rgb);
    }

    // Use Warnock's algorithm to remove hidden surfaces
    private void warnockHSR(int minX, int minY, int maxX, int maxY, List<Triangle> triangles) {
        // Handle invalid inputs
        if (minX >= maxX || minY >= maxY) {
            return;
        }

        // Add triangles partially or fully inside region
        List<Triangle> candidates = new ArrayList<>();
        for (Triangle t : triangles) {
            Point p1 = t.getP1();
            Point p2 = t.getP2();
            Point p3 = t.getP3();

            float left = Math.min(p1.getX(), Math.min(p2.getX(), p3.getX()));
            float right = Math.max(p1.getX(), Math.max(p2.getX(), p3.getX()));
            float top = Math.min(p1.getY(), Math.min(p2.getY(), p3.getY()));
            float bottom = Math.max(p1.getY(), Math.max(p2.getY(), p3.getY()));

            if (right >= minX && left < maxX && bottom >= minY && top < maxY) {
                candidates.add(t);
            }
        }

        // Base case 1: No triangles in region
        // Do nothing
        if (candidates.size() == 0) {
            return;
        }

        // Base case 2: Only one triangle in region
        // Draw the part of the triangle that is in the region
        if (candidates.size() == 1) {
            fillTriangle(candidates.get(0), candidates.get(0).getColor(), minX, minY, maxX, maxY);
            return;
        }

        // Base case 3: One triangle covers all others
        // Fill the region with that triangle's color
        for (Triangle t : candidates) {
            boolean coversRegion = isInTriangle(minX + 0.5f, minY + 0.5f, t) && 
                                    isInTriangle(minX + 0.5f, maxY - 0.5f, t) && 
                                    isInTriangle(maxX - 0.5f, minY + 0.5f, t) && 
                                    isInTriangle(maxX - 0.5f, maxY - 0.5f, t);
            boolean coversTriangles = isFrontmost(t, candidates, minX, minY, maxX, maxY);
            if (coversRegion && coversTriangles) {
                for (int i = minY; i < maxY; i++) {
                    for (int j = minX; j < maxX; j++) {
                        pixels[i * renderWidth + j] = t.getColor().getRGB();
                    }
                }
                return;
            }
        }
        
        // Base case 4: Region is one pixel
        // Decide which triangle's color to set that pixel to (closest triangle wins)
        if (maxX - minX == 1 && maxY - minY == 1) {
            float minDepth = Float.POSITIVE_INFINITY;

            float x = minX + 0.5f;
            float y = minY + 0.5f;

            for (Triangle t : candidates) {
                if (!isInTriangle(x, y, t)) {
                    continue;
                }

                float depth = getDepth(t, x, y);

                if (depth < minDepth) {
                    minDepth = depth;
                    pixels[minY * renderWidth + minX] = t.getColor().getRGB();
                }
            }

            return;
        }

        // Divide region into four quadrants
        int midX = (minX + maxX) / 2;
        int midY = (minY + maxY) / 2;

        warnockHSR(minX, minY, midX, midY, candidates); // Upper-left quadrant
        warnockHSR(midX, minY, maxX, midY, candidates); // Upper-right quadrant
        warnockHSR(minX, midY, midX, maxY, candidates); // Lower-left quadrant
        warnockHSR(midX, midY, maxX, maxY, candidates); // Lower-right quadrant
    }

    // Returns true if t is in front of every candidate
    private boolean isFrontmost(Triangle t, List<Triangle> candidates, 
                                float minX, float minY, float maxX, float maxY) {
        minX += 0.5f;
        maxX -= 0.5f;
        minY += 0.5f;
        maxY -= 0.5f;

        for (Triangle other : candidates) {
            if (t == other) {
                continue;
            }

            if (getDepth(t, minX, minY) > getDepth(other, minX, minY) || 
                getDepth(t, minX, maxY) > getDepth(other, minX, maxY) || 
                getDepth(t, maxX, minY) > getDepth(other, maxX, minY) || 
                getDepth(t, maxX, maxY) > getDepth(other, maxX, maxY))
            {
                return false;
            }
        }

        return true;
    }

    // Get the z-coordinate of a point inside a triangle using barycentric interpolation
    private float getDepth(Triangle t, float x, float y) {
        Point p1 = t.getP1();
        Point p2 = t.getP2();
        Point p3 = t.getP3();

        float area = edgeFunction(p1, p2, p3.getX(), p3.getY());

        float wA = edgeFunction(p2, p3, x, y) / area;
        float wB = edgeFunction(p3, p1, x, y) / area;
        float wC = edgeFunction(p1, p2, x, y) / area;

        return wA * p1.getZ() + wB * p2.getZ() + wC * p3.getZ();
    }

    public static void main(String[] args) {
        App canvas = new App();

        JFrame frame = new JFrame("3D Object Renderer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(canvas);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        frame.setResizable(false);

        canvas.start();
    }
}

/*
// Draw the outline of a triangle
private void drawTriangle(Triangle t, Color color) {
    drawLine(t.getP1(), t.getP2());
    drawLine(t.getP2(), t.getP3());
    drawLine(t.getP3(), t.getP1());

    fillTriangle(t, color);
}

// Draw a line via Bresenham's line algorithm
private void drawLine(Point p1, Point p2) {
    int x1 = (int) p1.getX();
    int x2 = (int) p2.getX();
    int y1 = (int) p1.getY();
    int y2 = (int) p2.getY();

    int dx = Math.abs(x1 - x2); // Change in x
    int dy = Math.abs(y1 - y2); // Change in y
    int sx = x1 < x2 ? 1 : -1; // Direction from x1 to x2
    int sy = y1 < y2 ? 1 : -1; // Direction from y1 to y2
    int err = dx - dy; // Error (tracks drift from true line)

    while (true) {
        if (x1 >= 0 && x1 < renderWidth && y1 >= 0 && y1 < renderHeight) {
            pixels[y1 * renderWidth + x1] = color;
        }
        if (x1 == x2 && y1 == y2) { // End condition
            break;
        }

        int e2 = 2 * err; // Multiply error by 2 to remove fractions
        if (e2 > -dy) {
            err -= dy;
            x1 += sx;
        }
        if (e2 < dx) {
            err += dx;
            y1 += sy;
        }
    }
}
*/