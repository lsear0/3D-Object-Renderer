package src;

public class Triangle {
    private Point p1;
    private Point p2;
    private Point p3;

    public Triangle(Point p1, Point p2, Point p3) {
        this.p1 = p1;
        this.p2 = p2;
        this.p3 = p3;
    }

    public Point getP1() { return p1; }
    public void setP1(Point p1) { this.p1 = p1; }
    public void setP1(Matrix m) {
        if (p1 == null) {
            p1 = new Point(0, 0, 0);
        }
        p1.set(0, 0, m.get(0, 0));
        p1.set(1, 0, m.get(1, 0));
        p1.set(2, 0, m.get(2, 0));
        p1.set(3, 0, m.get(3, 0));
    }

    public Point getP2() { return p2; }
    public void setP2(Point p2) { this.p2 = p2; }
    public void setP2(Matrix m) {
        if (p2 == null) {
            p2 = new Point(0, 0, 0);
        }
        p2.set(0, 0, m.get(0, 0));
        p2.set(1, 0, m.get(1, 0));
        p2.set(2, 0, m.get(2, 0));
        p2.set(3, 0, m.get(3, 0));
    }

    public Point getP3() { return p3; }
    public void setP3(Point p3) { this.p3 = p3; }
    public void setP3(Matrix m) {
        if (p3 == null) {
            p3 = new Point(0, 0, 0);
        }
        p3.set(0, 0, m.get(0, 0));
        p3.set(1, 0, m.get(1, 0));
        p3.set(2, 0, m.get(2, 0));
        p3.set(3, 0, m.get(3, 0));
    }
}
