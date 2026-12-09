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

    // Getters and setters
    public int length() { return length; }
    public int width() { return width; }

    public float get(int x, int y) {
        return matrix[y][x]; // 2D array elements are ordered by y-coordinate first
    }
    public void set(int x, int y, float val) { matrix[y][x] = val; }

    // Print all values in the matrix (debug)
    public void print(String name) {
        System.out.println("Name: " + name + " (" + length + "x" + width + ")");
        for (int i = 0; i < length; i++) {
            System.out.print("[ ");
            for (int j = 0; j < width; j++) {
                System.out.print(matrix[i][j] + " ");
            }
            System.out.println(" ]");
        }
        System.out.println();
    }
}