package src;

import java.awt.*;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.List;
import javax.swing.JFrame;

public class App extends Canvas implements Runnable {
    private final int pixelScale = 1;
    private final int color = 0xFFFFFF;

    private final int windowWidth = 600;
    private final int windowHeight = 400;

    private final int renderWidth = windowWidth / pixelScale;
    private final int renderHeight = windowHeight / pixelScale;

    private final BufferedImage frame = new BufferedImage(renderWidth, renderHeight, BufferedImage.TYPE_INT_RGB);

    // color buffer
    private final int[] pixels = ((DataBufferInt) frame.getRaster().getDataBuffer()).getData();

    // depth buffer
    private final float[] zBuffer = new float[renderWidth * renderHeight];

    public App() {
        setPreferredSize(new Dimension(windowWidth, windowHeight));
    }

    private void start() {
        new Thread(this).start();
    }

    @Override
    public void run() {
        createBufferStrategy(2);
        BufferStrategy bs = getBufferStrategy();
        
        int elapsedTime = 0; // used for object rotation
        while (true) {
            // clear buffers
            java.util.Arrays.fill(pixels, 0x000000);
            java.util.Arrays.fill(zBuffer, Float.POSITIVE_INFINITY);

            // render frame
            renderScene(elapsedTime);

            // draw frame on canvas
            Graphics2D graphics = (Graphics2D) bs.getDrawGraphics();
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            graphics.drawImage(frame, 0, 0, getWidth(), getHeight(), null);
            graphics.dispose();
            bs.show();

            // update elapsed time
            elapsedTime++;
        }
    }

    private void renderScene(int elapsedTime) {
        // rotation matrices
        float theta = elapsedTime / 1000f;

        Matrix zRotation = new Matrix(4, 4);
        zRotation.set(0, 0, (float) Math.cos(theta));
        zRotation.set(1, 0, (float) Math.sin(theta));
        zRotation.set(0, 1, (float) -Math.sin(theta));
        zRotation.set(1, 1, (float) Math.cos(theta));
        zRotation.set(2, 2, 1.0f);
        zRotation.set(3, 3, 1.0f);

        Matrix xRotation = new Matrix(4, 4);
        xRotation.set(0, 0, 1.0f);
        xRotation.set(1, 1, (float) Math.cos(theta* 0.5f));
        xRotation.set(2, 1, (float) Math.sin(theta * 0.5f));
        xRotation.set(1, 2, (float) -Math.sin(theta * 0.5f));
        xRotation.set(2, 2, (float) Math.cos(theta * 0.5f));
        xRotation.set(3, 3, 1.0f);

        float fNear = 0.1f;
        float fFar = 1000.0f;
        float fFov = 90.0f;
        float fFovRad = 1.0f / (float) Math.tan(fFov * 0.5f / 180.0f * Math.PI);
        float fAspectRatio = (float) renderHeight / (float) renderWidth;

        // projection matrix
        Matrix projectionMatrix = new Matrix(4, 4);
        projectionMatrix.set(0, 0, fAspectRatio * fFovRad);
        projectionMatrix.set(1, 1, fFovRad);
        projectionMatrix.set(2, 2, fFar / (fFar - fNear));
        projectionMatrix.set(2, 3, (-fFar * fNear) / (fFar - fNear));
        projectionMatrix.set(3, 2, 1.0f);
        projectionMatrix.set(3, 3, 0.0f);

        MatrixOperator op = new MatrixOperator();

        Cube cube = new Cube();
        List<Triangle> list = cube.getTriangles();
        
        for (int i = 0; i < list.size(); i++) {
            Triangle triangle = list.get(i);

            // Rotation
            Triangle rotatedTriangle = new Triangle(null, null, null);

            rotatedTriangle.setP1(op.multiply(triangle.getP1(), zRotation));
            rotatedTriangle.setP2(op.multiply(triangle.getP2(), zRotation));
            rotatedTriangle.setP3(op.multiply(triangle.getP3(), zRotation));

            rotatedTriangle.setP1(op.multiply(rotatedTriangle.getP1(), xRotation));
            rotatedTriangle.setP2(op.multiply(rotatedTriangle.getP2(), xRotation));
            rotatedTriangle.setP3(op.multiply(rotatedTriangle.getP3(), xRotation));


            // Translation
            rotatedTriangle.getP1().set(2, 0, rotatedTriangle.getP1().getZ() + 2.0f);
            rotatedTriangle.getP2().set(2, 0, rotatedTriangle.getP2().getZ() + 2.0f);
            rotatedTriangle.getP3().set(2, 0, rotatedTriangle.getP3().getZ() + 2.0f);


            // Projection
            Triangle projectedTriangle = new Triangle(null, null, null);

            projectedTriangle.setP1(op.multiply(rotatedTriangle.getP1(), projectionMatrix));
            projectedTriangle.getP1().divideByW();
            projectedTriangle.getP1().add(1.0f, 1.0f);
            projectedTriangle.getP1().multiply(0.5f * (float) renderWidth, 0.5f * (float) renderHeight);

            projectedTriangle.setP2(op.multiply(rotatedTriangle.getP2(), projectionMatrix));
            projectedTriangle.getP2().divideByW();
            projectedTriangle.getP2().add(1.0f, 1.0f);
            projectedTriangle.getP2().multiply(0.5f * (float) renderWidth, 0.5f * (float) renderHeight);

            projectedTriangle.setP3(op.multiply(rotatedTriangle.getP3(), projectionMatrix));
            projectedTriangle.getP3().divideByW();
            projectedTriangle.getP3().add(1.0f, 1.0f);
            projectedTriangle.getP3().multiply(0.5f * (float) renderWidth, 0.5f * (float) renderHeight);

            drawTriangle(projectedTriangle);
        }
    }

    private void drawTriangle(Triangle t) {
        drawLine(t.getP1(), t.getP2());
        drawLine(t.getP2(), t.getP3());
        drawLine(t.getP3(), t.getP1());
    }

    // Draws a line via Bresenham's line algorithm
    private void drawLine(Point p1, Point p2) {
        int x1 = (int) p1.getX();
        int x2 = (int) p2.getX();
        int y1 = (int) p1.getY();
        int y2 = (int) p2.getY();

        int dx = Math.abs(x1 - x2); // change in x
        int dy = Math.abs(y1 - y2); // change in y
        int sx = x1 < x2 ? 1 : -1; // direction from x1 to x2
        int sy = y1 < y2 ? 1 : -1; // direction from y1 to y2
        int err = dx - dy;

        while (true) {
            if (x1 >= 0 && x1 < renderWidth && y1 >= 0 && y1 < renderHeight) {
                pixels[y1 * renderWidth + x1] = color;
            }
            if (x1 == x2 && y1 == y2) {
                break;
            }

            int e2 = 2 * err;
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