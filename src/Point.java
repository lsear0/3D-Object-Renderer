package src;

public class Point extends Matrix {

    public Point(float x, float y, float z) {
        // Width is set to 4 to allow points to be multiplied by the 4x4 projection matrix
        super(1, 4);

        // (x, y, z, w)
        set(0, 0, x);
        set(1, 0, y);
        set(2, 0, z);
        set(3, 0, 1.0f); // w is always set to 1 initially, no need for caller input
    }

    // Getters and setters
    public float getX() { return get(0, 0); }
    public void setX(float x) { set(0, 0, x); }

    public float getY() { return get(1, 0); }
    public void setY(float y) { set(1, 0, y); }

    public float getZ() { return get(2, 0); }
    public void setZ(float z) { set(2, 0, z); }

    public float getW() { return get(3, 0); }
    public void setW(float w) { set(3, 0, w); }

    // Needed to shift objects into view
    public void add(float xAdd, float yAdd, float zAdd, float wAdd) {
        set(0, 0, getX() + xAdd);
        set(1, 0, getY() + yAdd);
        set(2, 0, getZ() + zAdd);
        set(3, 0, getW() + wAdd);
    }

    // Needed to scale objects up and into view
    public void multiply(float xMult, float yMult, float zMult, float wMult) {
        set(0, 0, getX() * xMult);
        set(1, 0, getY() * yMult);
        set(2, 0, getZ() * zMult);
        set(3, 0, getW() * wMult);
    }

    // For each point, we need to divide x, y, and z by w to create the illusion of depth
    public void divide(float xDiv, float yDiv, float zDiv, float wDiv) {
        // Checks for division by zero using ternary operators
        // (condition) ? true : false
        set(0, 0, (xDiv == 0.0f) ? 0.0f : getX() / xDiv);
        set(1, 0, (yDiv == 0.0f) ? 0.0f : getY() / yDiv);
        set(2, 0, (zDiv == 0.0f) ? 0.0f : getZ() / zDiv);
        set(3, 0, (wDiv == 0.0f) ? 0.0f : getW() / wDiv);
    }
}
