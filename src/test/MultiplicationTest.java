package src.test;

import org.junit.jupiter.api.Test;

import src.Matrix;
import src.MatrixOperator;
import src.Point;

public class MultiplicationTest {
    @Test
    void multiplicationTest () {
        Matrix a = new Matrix(new float[][]{
            {1, 2, 3}, 
            {4, 5, 6}, 
            {7, 8, 9}
        });
        Matrix b = new Matrix(new float[][]{
            {10, 11, 12}, 
            {13, 14, 15}, 
            {16, 17, 18}
        });

        MatrixOperator op = new MatrixOperator();

        // A x B test
        Matrix aTimesB = op.multiply(a, b);
        Matrix aTimesB_expected = new Matrix(new float[][]{
            {84, 90, 96}, 
            {201, 216, 231}, 
            {318, 342, 366}
        });

        TestingTools.compare(aTimesB, aTimesB_expected, "A x B failed");

        // B x A test
        Matrix bTimesA = op.multiply(b, a);
        Matrix bTimesA_expected = new Matrix(new float[][]{
            {138, 171, 204}, 
            {174, 216, 258}, 
            {210, 261, 312}
        });

        TestingTools.compare(bTimesA, bTimesA_expected, "B x A failed");
    }

    @Test
    void strassenMultiplicationTest () {
        Matrix a = new Matrix(new float[][]{
            {1, 2, 3}, 
            {4, 5, 6}, 
            {7, 8, 9}
        });
        Matrix b = new Matrix(new float[][]{
            {10, 11, 12}, 
            {13, 14, 15}, 
            {16, 17, 18}
        });

        MatrixOperator op = new MatrixOperator();

        // A x B test
        Matrix aTimesB = op.strassenMultiply(a, b);
        Matrix aTimesB_expected = new Matrix(new float[][]{
            {84, 90, 96}, 
            {201, 216, 231}, 
            {318, 342, 366}
        });

        TestingTools.compare(aTimesB, aTimesB_expected, "A x B failed");

        // B x A test
        Matrix bTimesA = op.strassenMultiply(b, a);
        Matrix bTimesA_expected = new Matrix(new float[][]{
            {138, 171, 204}, 
            {174, 216, 258}, 
            {210, 261, 312}
        });

        TestingTools.compare(bTimesA, bTimesA_expected, "B x A failed");

        // Point x Projection Matrix test
        Point p = new Point(1.0f, 1.0f, 1.0f);

        Matrix projectionMatrix = new Matrix(new float[][]{
            {1.5f, 0f, 0f, 0f},
            {0f, 1.0f, 0f, 0f},
            {0f, 0f, 1.0f, 1.0f},
            {0f, 0f, -0.1f, 0f}
        });

        Matrix pTimesProj = op.strassenMultiply(p, projectionMatrix);
        Point expected = new Point(1.5000001f, 1.0f, 0.9f);

        TestingTools.compare(pTimesProj, expected, "Point x Projection Matrix failed");
    }
}
