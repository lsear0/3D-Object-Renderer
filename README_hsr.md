# Project Summary

This project expands on an existing 3D object renderer by displaying meshes as solid objects rather than wireframes, shading the faces of a mesh, and implementing hidden surface removal.

Warnock's divide-and-conquer algorithm is used to implement hidden surface removal. In it, the screen is repeatedly divided into four quadrants until a base case is reached (such as there being no triangles in a quadrant).

In addition, several helper functions simplify the implementation of Warnock's algorithm and/or help with drawing the triangles on screen. These are listed below.


# New Functions

1. warnockHSR - Implements Warnock's algorithm, checking for base cases before recursively splitting the region into four quadrants.

2. isFrontmost - Returns true if a triangle is in front of a list of candidate triangles (used in a base case in Warnock's algorithm).

3. getDepth - Estimates the z-coordinate of a point inside a triangle using barycentric interpolation (used in isFrontmost).

4. fillTriangle - Draws and fills the part of the triangle inside the given bounds (used in a base case in Warnock's algorithm).

5. isInTriangle - Returns true if a point is inside a triangle (used in fillTriangle).

6. edgeFunction - Used to tell which side of a line a point is on (used in isInTriangle).

7. shadeTriangle - Returns a color based on a dot product. A dot product tells us how directly a ray of light hit a face in a mesh. A higher dot product indicates a more direct hit, meaning a lighter color should be returned.