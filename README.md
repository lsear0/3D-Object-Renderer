# Project Summary

This project displays a 3D rotating cube on screen by initializing a mesh in 3D space and then drawing it on a 2D image, frame-by-frame. It does so by multiplying the points of that cube by several matrices (most notably the projection matrix).

Rather than multiplying matrices using the traditional O(n^3) approach, matrices are multiplied using Strassen's fast matrix multiplication algorithm. Though the time complexity of Strassen's algorithm is lower, in this case the algorithm is actually slightly slower due to the small size of the matrices we are multiplying.


# Files / Classes

App.java
- Responsible for rendering the cube on screen
- Multiplies the cube's points by a rotation matrix, translates them away from the camera, then multiplies them by a projection matrix
- Draws the individual lines of the cube via Bresenham's algorithm

Cube.java
- Represents a cube in 3D space centered at the origin
- Constructor takes a scale parameter which can be used to adjust the cube's size

Matrix.java
- Implements matrices as 2D floating point arrays
- Contains basic getters and setters (matrix operations are reserved for the MatrixOperator class)

MatrixOperator.java
- Handles all matrix operations (add, subtract, multiply, strassenMultiply, append, split, strassenSplit)
- add, subtract, and multiply are self-explanatory (multiply uses the O(n^3) approach)
- strassenMultiply uses Strassen's algorithm to multiply matrices w/ time complexity O(n^2.807)
- append(a, b, ...) returns a new matrix with b attached to a (either to the right of a or below a)
- split(a, ...) splits a matrix into two submatrices (either horizontally or vertically)
- strassenSplit(a, ...) splits a matrix into two submatrices of equal size (padding extra space with zeroes)

Mesh.java
- Cube is a subclass of this class
- A mesh is just a group of triangles which can be drawn onscreen

Point.java
- A singular point in 3D space
- Contains an extra "w" coordinate which helps with displaying depth
- The add, multiply, and divide methods can be used to shift and/or scale a point

Triangle.java
- Consists of 3 points
- Implements getters and setters as well as copiers to create deep copies of points (which is useful in the rendering loop in App.java)

/test
- Contains tests verifying the correctness of the functions in MatrixOperator.java