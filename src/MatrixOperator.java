package src;

public class MatrixOperator {

    public MatrixOperator() {};

    // Sum two matrices (must have the same dimensions)
    public Matrix add(Matrix a, Matrix b) {
        // Return null if both matrices are null
        if (a == null && b == null) {
            return null;
        }

        // If one matrix is null, return the other
        if (a == null) {
            return b;
        } else if (b == null) {
            return a;
        }

        // Matrices must have the same dimensions
        if (a.length() != b.length() || a.width() != b.width()) {
            return null;
        }

        // Add corresponding elements
        Matrix sum = new Matrix(a.length(), a.width());
        for (int i = 0; i < a.length(); i++) {
            for (int j = 0; j < a.width(); j++) {
                float val = a.get(j, i) + b.get(j, i);
                sum.set(j, i, val);
            }
        }

        return sum;
    }

    // Subtract the values of matrix b from the corresponding values of matrix a
    public Matrix subtract(Matrix a, Matrix b) {
        // Return null if both matrices are null
        if (a == null && b == null) {
            return null;
        }

        // If one matrix is null, return the other
        if (a == null) {
            return b;
        } else if (b == null) {
            return a;
        }

        // Matrices must have the same dimensions
        if (a.length() != b.length() || a.width() != b.width()) {
            return null;
        }

        // Subtract corresponding elements
        Matrix difference = new Matrix(a.length(), a.width());
        for (int i = 0; i < a.length(); i++) {
            for (int j = 0; j < a.width(); j++) {
                float val = a.get(j, i) - b.get(j, i);
                difference.set(j, i, val);
            }
        }

        return difference;
    }

    // Multiply matrix a by matrix b (standard O(n^3) approach)
    public Matrix multiply(Matrix a, Matrix b) {
        // Return null if both matrices are null
        if (a == null && b == null) {
            return null;
        }

        // If one matrix is null, return the other
        if (a == null) {
            return b;
        } else if (b == null) {
            return a;
        }

        // The product of two matrices with dimensions m x n and n x k has dimensions m x k
        Matrix product = new Matrix(a.length(), b.width());

        // Multiply matrices
        for (int i = 0; i < product.length(); i++) {
            for (int j = 0; j < product.width(); j++) {
                // c[0][0] = (a[0][0] * b[0][0]) + (a[1][0] * b[0][1]) + ...
                float val = 0;
                for (int k = 0; k < a.width(); k++) {
                    val += a.get(k, i) * b.get(j, k);
                }
                product.set(j, i, val);
            }
        }

        return product;
    }
    
    // Strassen's fast matrix multiplication algorithm w/ time complexity O(n^2.807)
    public Matrix strassenMultiply(Matrix a, Matrix b) {
        // Return null if both matrices are null
        if (a == null && b == null) {
            return null;
        }

        // If one matrix is null, return the other
        if (a == null) {
            return b;
        } else if (b == null) {
            return a;
        }

        // Base case: both matrices are 1x1, so we just multiply their only values
        if (a.length() == 1 && a.width() == 1 && b.length() == 1 && b.width() == 1) {
            return new Matrix(new float[][]{{a.get(0, 0) * b.get(0, 0)}});
        }

        // Split a and b into four quadrants each
        // First number indicates row, second indicates column (1-indexed)
        Matrix a11 = strassenSplit(strassenSplit(a, true)[0], false)[0]; // A's upper left quadrant
        Matrix a12 = strassenSplit(strassenSplit(a, true)[0], false)[1]; // A's upper right quadrant
        Matrix a21 = strassenSplit(strassenSplit(a, true)[1], false)[0]; // A's lower left quadrant
        Matrix a22 = strassenSplit(strassenSplit(a, true)[1], false)[1]; // A's lower right quadrant
        
        Matrix b11 = strassenSplit(strassenSplit(b, true)[0], false)[0]; // B's upper left quadrant
        Matrix b12 = strassenSplit(strassenSplit(b, true)[0], false)[1]; // B's upper right quadrant
        Matrix b21 = strassenSplit(strassenSplit(b, true)[1], false)[0]; // B's lower left quadrant
        Matrix b22 = strassenSplit(strassenSplit(b, true)[1], false)[1]; // B's lower right quadrant

        // Calculate seven products
        // Java unfortunately doesn't allow us to override operators (+, -, *, etc.) so this can look a bit messy.
        // I've included comments next to each line for clarity.
        Matrix M1 = strassenMultiply(add(a11, a22), add(b11, b22));         // (a11 + a22)(b11 + b22)
        Matrix M2 = strassenMultiply(add(a21, a22), b11);                   // (a21 + a22)b11
        Matrix M3 = strassenMultiply(a11, subtract(b12, b22));              // a11(b12 - b22)
        Matrix M4 = strassenMultiply(a22, subtract(b21, b11));              // a22(b21 - b11)
        Matrix M5 = strassenMultiply(add(a11, a12), b22);                   // (a11 + a12)b22
        Matrix M6 = strassenMultiply(subtract(a21, a11), add(b11, b12));    // (a21 - a11)(b11 + b12)
        Matrix M7 = strassenMultiply(subtract(a12, a22), add(b21, b22));    // (a12 - a22)(b21 + b22)

        // Perform arithmetic on submatrices to get our product's four quadrants
        Matrix Q1 = add(subtract(add(M1, M4), M5), M7);     // M1 + M4 - M5 + M7
        Matrix Q2 = add(M3, M5);                            // M3 + M5
        Matrix Q3 = add(M2, M4);                            // M2 + M4
        Matrix Q4 = add(add(subtract(M1, M2), M3), M6);     // M1 - M2 + M3 + M6

        // Combine quadrants (append Q1 to Q2 and Q3 to Q4, then append Q1Q2 to Q3Q4)
        Matrix untrimmedProduct = append(
            append(Q1, Q2, false), append(Q3, Q4, false), true);

        // Trim extra zeroes left by strassenSplit
        Matrix trimmedProduct = new Matrix(a.length(), b.width());
        for (int i = 0; i < trimmedProduct.length(); i++) {
            for (int j = 0; j < trimmedProduct.width(); j++) {
                trimmedProduct.set(j, i, untrimmedProduct.get(j, i));
            }
        }

        return trimmedProduct;
    }

    // Append matrix b to matrix a
    // Lengthwise: append b to the bottom of a
    // Widthwise (lengthwise == false): append b to the right of a
    public Matrix append(Matrix a, Matrix b, boolean lengthwise) {
        // Return null if both matrices are null
        if (a == null && b == null) {
            return null;
        }

        // If one matrix is null, return the other
        if (a == null) {
            return b;
        } else if (b == null) {
            return a;
        }

        // Reject invalid inputs
        if (lengthwise && a.width() != b.width()) {
            return null;
        }
        if (!lengthwise && a.length() != b.length()) {
            return null;
        }

        Matrix appended;
        int lengthOffset = 0;
        int widthOffset = 0;

        if (lengthwise) {
            appended = new Matrix(a.length() + b.length(), a.width());
            lengthOffset = a.length();
        } else {
            appended = new Matrix(a.length(), a.width() + b.width());
            widthOffset = a.width();
        }

        // Add a's values
        for (int i = 0; i < a.length(); i++) {
            for (int j = 0; j < a.width(); j++) {
                appended.set(j, i, a.get(j, i));
            }
        }

        // Add b's values
        for (int i = 0; i < b.length(); i++) {
            for (int j = 0; j < b.width(); j++) {
                appended.set(j + widthOffset, i + lengthOffset, b.get(j, i));
            }
        }

        return appended;
    }

    /*
    Splits a matrix into two submatrices (a and b)

    "index" is the point at which the split occurs. The first submatrix (a) will cover everything up to
    and including that index, and the second submatrix (b) will cover everything afterwards. Note that
    it is 0-indexed, so index = 0 still splits the top row or column from the rest of the matrix.

    Lengthwise: split b from the bottom of a
    Widthwise (lengthwise == false): split b from the right of a
    */
    public Matrix[] split(Matrix matrix, boolean lengthwise, int index) {
        // Return null is matrix is null
        if (matrix == null) {
            return null;
        }

        // For an out-of-bounds index, don't split the matrix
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
        int lengthOffset = 0;
        int widthOffset = 0;

        if (lengthwise) {
            a = new Matrix(index + 1, matrix.width());
            b = new Matrix(matrix.length() - (index + 1), matrix.width());
            lengthOffset = index + 1;
        } else {
            a = new Matrix(matrix.length(), index + 1);
            b = new Matrix(matrix.length(), matrix.width() - (index + 1));
            widthOffset = index + 1;
        }

        // Add a's values
        for (int i = 0; i < a.length(); i++) {
            for (int j = 0; j < a.width(); j++) {
                a.set(j, i, matrix.get(j, i));
            }
        }

        // Add b's values
        for (int i = 0; i < b.length(); i++) {
            for (int j = 0; j < b.width(); j++) {
                b.set(j, i, matrix.get(j + widthOffset, i + lengthOffset));
            }
        }

        // Return result as a matrix pair
        return new Matrix[]{a, b};
    }

    /*
    Splits a matrix into two submatrices of equal length.

    If a matrix's length is not evenly divisible by 2, extra space is allocated for the second
    submatrix to ensure both submatrices are of equal size. The extra space is filled with zeroes.
    */
    public Matrix[] strassenSplit(Matrix matrix, boolean lengthwise) {
        if (matrix == null) {
            return null;
        }

        Matrix a;
        Matrix b;
        int lengthOffset = 0;
        int widthOffset = 0;

        if (lengthwise) {
            a = new Matrix((matrix.length() + 1) / 2, matrix.width());
            b = new Matrix((matrix.length() + 1) / 2, matrix.width());
            lengthOffset = a.length();
        } else {
            a = new Matrix(matrix.length(), (matrix.width() + 1) / 2);
            b = new Matrix(matrix.length(), (matrix.width() + 1) / 2);
            widthOffset = a.width();
        }

        // Add a's values
        for (int i = 0; i < a.length(); i++) {
            for (int j = 0; j < a.width(); j++) {
                a.set(j, i, matrix.get(j, i));
            }
        }

        // Add b's values
        for (int i = 0; i < b.length(); i++) {
            for (int j = 0; j < b.width(); j++) {
                if (j + widthOffset >= matrix.width() || i + lengthOffset >= matrix.length) {
                    // Pad with zeroes
                    b.set(j, i, 0.0f);
                } else {
                    b.set(j, i, matrix.get(j + widthOffset, i + lengthOffset));
                }
            }
        }

        // Return result as a matrix pair
        return new Matrix[]{a, b};
    }
}
