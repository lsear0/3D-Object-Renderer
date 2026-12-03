package src;

public class Point extends Matrix {

    public Point(float x, float y, float z) {
        super(1, 3);

        // (x, y, z)
        set(0, 0, x);
        set(1, 0, y);
        set(2, 0, z);
    }

    public float getX() { return get(0, 0); }
    public float getY() { return get(1, 0); }
    public float getZ() { return get(2, 0); }
}
