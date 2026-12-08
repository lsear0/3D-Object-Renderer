package src;

public class Point extends Matrix {

    public Point(float x, float y, float z) {
        // width is set to 4 to allow points to be multiplied by the 4x4 projection matrix
        super(1, 4);

        // (x, y, z)
        set(0, 0, x);
        set(1, 0, y);
        set(2, 0, z);
        set(3, 0, 1);
    }

    public float getX() { return get(0, 0); }
    public float getY() { return get(1, 0); }
    public float getZ() { return get(2, 0); }
    public float getW() { return get(3, 0); }

    // For each point, we need to divide x, y, and z by w to create the illusion of depth
    public void divideByW() {
        if (getW() != 0.0f) {
            set(0, 0, getX() / getW());
            set(1, 0, getY() / getW());
            set(2, 0, getZ() / getW());
        }
    }

    // Needed to scale objects up and into view
    public void multiply(float xMult, float yMult) {
        set(0, 0, getX() * xMult);
        set(1, 0, getY() * yMult);
    }

    // Needed to shift objects into view
    public void add(float xAdd, float yAdd) {
        set(0, 0, getX() + xAdd);
        set(1, 0, getY() + yAdd);
    }
}
