package src;

public class Matrix {
    protected int length;
    protected int width;
    protected float[][] matrix;

    public Matrix(float[][] matrix) {
        this.length = matrix.length;
        this.width = matrix[0].length;
        this.matrix = matrix;
    }

    public Matrix(int length, int width) {
        this.length = length;
        this.width = width;

        matrix = new float[length][width];
    }

    public int length() { return length; }

    public int width() { return width; }

    public float get(int x, int y) {
        return matrix[y][x]; // 2D array elements are ordered by y-coordinate first
    }

    public void set(int x, int y, float val) { matrix[y][x] = val; }
}