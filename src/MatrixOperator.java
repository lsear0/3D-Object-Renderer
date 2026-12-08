package src;

public class MatrixOperator {
    
    public MatrixOperator() {};

    public Matrix add(Matrix a, Matrix b) {
        // reject invalid inputs
        if (a.length() != b.length() || a.width() != b.width()) {
            return null;
        }

        // add corresponding elements
        Matrix sum = new Matrix(a.length(), a.width());
        for (int i = 0; i < a.length(); i++) {
            for (int j = 0; j < a.width(); j++) {
                float val = a.get(j, i) + b.get(j, i);
                sum.set(j, i, val);
            }
        }

        return sum;
    }

    public Matrix subtract(Matrix a, Matrix b) {
        // reject invalid inputs
        if (a.length() != b.length() || a.width() != b.width()) {
            return null;
        }

        // subtract corresponding elements
        Matrix difference = new Matrix(a.length(), a.width());
        for (int i = 0; i < a.length(); i++) {
            for (int j = 0; j < a.width(); j++) {
                float val = a.get(j, i) - b.get(j, i);
                difference.set(j, i, val);
            }
        }

        return difference;
    }

    // Naive O(n^3) approach
    public Matrix multiply(Matrix a, Matrix b) {
        // reject invalid inputs
        if (a.width() != b.length()) {
            return null;
        }

        // the product of two matrices with dimensions m x n and n x k has dimensions m x k
        Matrix product = new Matrix(a.length(), b.width());

        // multiply matrices
        for (int i = 0; i < product.length(); i++) {
            for (int j = 0; j < product.width(); j++) {
                float val = 0;
                for (int k = 0; k < a.width(); k++) {
                    val += a.get(k, i) * b.get(j, k);
                }
                product.set(j, i, val);
            }
        }

        return product;
    }
    
    // Strassen's fast matrix multiplication algorithm
    public Matrix strassenMultiply(Matrix a, Matrix b) {
        // base case
        if (a.length() == 1 && a.width() == 1 && b.length() == 1 && b.width() == 1) {
            return new Matrix(new float[][]{{a.get(0, 0) * b.get(0, 0)}});
        }

        // reject invalid inputs
        if (a.width() != b.length()) {
            return null;
        }

        // initialize submatrices
        Matrix a11 = strassenSplit(strassenSplit(a, true)[0], false)[0]; // upper left quadrant
        Matrix a12 = strassenSplit(strassenSplit(a, true)[0], false)[1]; // upper right quadrant
        Matrix a21 = strassenSplit(strassenSplit(a, true)[1], false)[0]; // lower left quadrant
        Matrix a22 = strassenSplit(strassenSplit(a, true)[1], false)[1]; // lower right quadrant
        
        Matrix b11 = strassenSplit(strassenSplit(b, true)[0], false)[0]; // upper left quadrant
        Matrix b12 = strassenSplit(strassenSplit(b, true)[0], false)[1]; // upper right quadrant
        Matrix b21 = strassenSplit(strassenSplit(b, true)[1], false)[0]; // lower left quadrant
        Matrix b22 = strassenSplit(strassenSplit(b, true)[1], false)[1]; // lower right quadrant

        // calculate seven products
        Matrix M1 = strassenMultiply(add(a11, a22), add(b11, b22));         // (a11 + a22)(b11 + b22)
        Matrix M2 = strassenMultiply(add(a21, a22), b11);                   // (a21 + a22)b11
        Matrix M3 = strassenMultiply(a11, subtract(b12, b22));              // a11(b12 - b22)
        Matrix M4 = strassenMultiply(a22, subtract(b21, b11));              // a22(b21 - b11)
        Matrix M5 = strassenMultiply(add(a11, a12), b22);                   // (a11 + a12)b22
        Matrix M6 = strassenMultiply(subtract(a21, a11), add(b11, b12));    // (a21 - a11)(b11 + b12)
        Matrix M7 = strassenMultiply(subtract(a12, a22), add(b21, b22));    // (a12 - a22)(b21 + b22)

        // perform arithmetic on submatrices to get four quadrants
        Matrix Q1 = add(subtract(add(M1, M4), M5), M7);     // M1 + M4 - M5 + M7
        Matrix Q2 = add(M3, M5);                            // M3 + M5
        Matrix Q3 = add(M2, M4);                            // M2 + M4
        Matrix Q4 = add(add(subtract(M1, M2), M3), M6);     // M1 - M2 + M3 + M6

        // combine quadrants
        Matrix untrimmedProduct = append(append(Q1, Q2, false), append(Q3, Q4, false), true);

        // trim extra zeroes
        Matrix trimmedProduct = new Matrix(a.length(), b.width());
        for (int i = 0; i < trimmedProduct.length(); i++) {
            for (int j = 0; j < trimmedProduct.width(); j++) {
                trimmedProduct.set(j, i, untrimmedProduct.get(j, i));
            }
        }

        return trimmedProduct;
    }

    public Matrix append(Matrix a, Matrix b, boolean lengthwise) {
        // reject invalid inputs
        if (lengthwise && a.width() != b.width()) {
            return null;
        }
        if (!lengthwise && a.length() != b.length()) {
            return null;
        }

        Matrix appended;

        if (lengthwise) { // append b to the bottom of a
            appended = new Matrix(a.length() + b.length(), a.width());

            // add a's values
            for (int i = 0; i < a.length(); i++) {
                for (int j = 0; j < a.width(); j++) {
                    appended.set(j, i, a.get(j, i));
                }
            }

            // add b's values
            for (int i = 0; i < b.length(); i++) {
                for (int j = 0; j < b.width(); j++) {
                    appended.set(j, i + a.length(), b.get(j, i));
                }
            }
        } else { // append b to the right of a
            appended = new Matrix(a.length(), a.width() + b.width());

            // add a's values
            for (int i = 0; i < a.length(); i++) {
                for (int j = 0; j < a.width(); j++) {
                    appended.set(j, i, a.get(j, i));
                }
            }

            // add b's values
            for (int i = 0; i < b.length(); i++) {
                for (int j = 0; j < b.width(); j++) {
                    appended.set(j + a.length(), i, b.get(j, i));
                }
            }
        }

        return appended;
    }

    /*
    Splits a matrix into two submatrices.

    "index" is the point at which the split occurs. The first submatrix will cover everything up to
    and including that index, and the second submatrix will cover everything afterwards. Note that
    it is 0-indexed, so index = 0 still splits the top row or column from the rest of the matrix.
    */
    public Matrix[] split(Matrix matrix, boolean lengthwise, int index) {
        // reject invalid inputs
        if (index < 0) {
            return new Matrix[]{null, matrix};
        }
        if (lengthwise && index >= matrix.length()) {
            return new Matrix[]{matrix, null};
        }
        if (!lengthwise && index >= matrix.width()) {
            return new Matrix[]{matrix, null};
        }

        Matrix a;
        Matrix b;

        if (lengthwise) { // split b from the bottom of a
            a = new Matrix(index + 1, matrix.width());
            b = new Matrix(matrix.length() - (index + 1), matrix.width());

            // add a's values
            for (int i = 0; i < a.length(); i++) {
                for (int j = 0; j < a.width(); j++) {
                    a.set(j, i, matrix.get(j, i));
                }
            }

            // add b's values
            for (int i = 0; i < b.length(); i++) {
                for (int j = 0; j < b.width(); j++) {
                    b.set(j, i, matrix.get(j, i + index + 1));
                }
            }
        } else { // split b from the right of a
            a = new Matrix(matrix.length(), index + 1);
            b = new Matrix(matrix.length(), matrix.width() - (index + 1));

            // add a's values
            for (int i = 0; i < a.length(); i++) {
                for (int j = 0; j < a.width(); j++) {
                    a.set(j, i, matrix.get(j, i));
                }
            }

            // add b's values
            for (int i = 0; i < b.length(); i++) {
                for (int j = 0; j < b.width(); j++) {
                    b.set(j, i, matrix.get(j + index + 1, i));
                }
            }
        }

        return new Matrix[]{a, b};
    }

    /*
    Splits a matrix into two submatrices of equal length.

    If a matrix's length is not evenly divisible by 2, extra space is allocated for the second
    submatrix to ensure both submatrices are of equal size. The extra space is filled with zeroes.
    */
    public Matrix[] strassenSplit(Matrix matrix, boolean lengthwise) {
        Matrix a;
        Matrix b;

        if (lengthwise) { // split b from the bottom of a
            a = new Matrix((matrix.length() + 1) / 2, matrix.width());
            b = new Matrix((matrix.length() + 1) / 2, matrix.width());

            // add a's values
            for (int i = 0; i < a.length(); i++) {
                for (int j = 0; j < a.width(); j++) {
                    a.set(j, i, matrix.get(j, i));
                }
            }

            // add b's values
            for (int i = a.length(); i < matrix.length(); i++) {
                for (int j = 0; j < b.width(); j++) {
                    b.set(j, i - a.length(), matrix.get(j, i));
                }
            }
        } else { // split b from the right of a
            a = new Matrix(matrix.length(), (matrix.width() + 1) / 2);
            b = new Matrix(matrix.length(), (matrix.width() + 1) / 2);

            // add a's values
            for (int i = 0; i < a.length(); i++) {
                for (int j = 0; j < a.width(); j++) {
                    a.set(j, i, matrix.get(j, i));
                }
            }

            // add b's values
            for (int i = 0; i < b.length(); i++) {
                for (int j = a.width(); j < matrix.width(); j++) {
                    b.set(j - a.width(), i, matrix.get(j, i));
                }
            }
        }

        return new Matrix[]{a, b};
    }
}
