Entry 1 - 11/21

Prior to today, I had very little knowledge of 3D graphics and how to even begin implementing them. I watched part of a YouTube tutorial to get some idea of how a 3D graphics engine should work.

It turns out that each object in a 3D world can be displayed using only triangles, since a triangle is the simplest 2D shape. So, I added classes for points, triangles, and meshes to the project. A triangle is 3 points, and a mesh is multiple triangles.

I also added a matrix class with matrix multiplication, though I haven't implemented Strassen's fast algorithm yet. I tested it in Main.java and it appears to be correct, though I only ran a couple of tests so I'm not 100% sure.

The project seems a lot more doable now, though there's still many unknowns for me, such as how to implement a camera.


Entry 2 - 11/24

Today I worked on implementing Strassen's fast matrix multiplication algorithm. I spent some time learning how the algorithm actually works and how to implement it in Java.

I found that, in order to implement the algorithm, I would need two additional methods for adding and subtracting matrices, and preferably a method for appending two matrices (either lengthwise or widthwise).

I implemented these three methods, and also moved every matrix operation from the Matrix class itself to a new class called MatrixOperator. I think having all the arithmetic in a separate class tidies up the code a bit.

Tomorrow I plan to finish implementing Strassen's algorithm, then I'll use it to render 3D objects.


Entry 3 - 11/27

I mentioned in the last entry that I wanted to implement Strassen's algorithm. I didn't get around to that today, but I did implement some things that will prove very helpful later on in the project.

Firstly, I implemented a split function which splits a matrix A into two submatrices. The caller can choose whether that split is lengthwise or widthwise, and the index it happens at. This function will save a lot of time when I actually implement Strassen's algorithm, since some of the steps involve splitting a matrix into submatrices.

Secondly, I implemented tests for the MatrixOperator class. Specifically, there are tests for addition, subtraction, appending, splitting, and (standard) multiplying. These are nice to have because it means I can verify that the functions actually work correctly. Subsequently, I shouldn't run into as many unexpected bugs later down the line.


Entry 4 - 11/30

Today I finished the strassenMultiply method in the MatrixOperator class, which multiplies two matrices using Strassen's algorithm. I wrote some tests which I used to verify that the algorithm works correctly.

I also wrote the strassenSplit helper function which is an offshoot of the split function that (1) splits a matrix in two equally-sized submatrices by default and (2) pads any extra space with zeroes.

On top of that, I made some design changes, such as having matrices store float values rather than integer values and having the Point class extend the Matrix class (since a point can be thought of as a 1x3 matrix).

My next goal is to use what I've written so far to display a cube on screen. I'm planning on using the BufferedImage class to do this.


Entry 5 - 12/2

Today I implemented most of the 3D engine that will actually render objects on screen. It works by drawing individual triangles in a mesh, which is done by drawing three lines. I implemented Bresenham's line algorithm to draw each line, though I haven't properly tested it yet.

Before drawing each triangle, a copy of it is made and multiplied by a projection matrix (which is where strassenMultiply comes in handy). The projection matrix essentially just takes a point and converts its location in 3D space into its location in 2D space. If you do this with every point, you'll get a 2D image that looks like a 3D image.

My next goal is to finish the 3D engine implementation and render a rotating cube on screen.


Entry 6 - 12/4

Today I continued implementing the 3D engine. I also added three helper methods to the Point class:

1. divideByW() - This divides the x, y, and z coordinates by a hidden fourth coordinate, w. This is something that needs to be done to every point being projected on screen. Long story short, it allows depth to be displayed properly.

2. multiply(float xMult, float yMult) - This multiplies the x and y coordinates by xMult and yMult, respectively. This is done to scale objects to fill the screen. For example, a cube's vertices may have x, y, and z coordinates all between 0 and 1. If we drew this cube object on screen directly, it would only occupy a few pixels in the top left corner. Multiplying by the screen's width and height allow the object to scale into view.

3. add(float xAdd, float yAdd) - This is similar to the multiply method, but it adds values rather than multiplying by them. The x and y coordinates of every point are increased by 1 before they are multiplied. This is done to ensure every point's x and y coordinates are positive, which is required before they are drawn on screen.

Tomorrow I'm hoping to finish the entire 3D engine implementation.


Entry 7 - 12/8

I finally have a 3D rotating cube on screen! I spent today mostly fixing bugs with the program (of which there were many). The only major remaining bug is an unknown bug with strassenMultiply in which using it for rotation and/or projection causes the screen to be entirely blank. For now I'm just using the naive matrix multiplication method as a substitute.

My next two goals are to fix the bug with strassenMultiply and clean up the code (by removing redundant/duplicated code, improving readability, and adding more comments throughout the files). After that I'll essentially be finished with the project.


Entry 8 - 12/9

The project is now complete. I fixed the bug in strassenMultiply (it was a small typo which caused incorrect results when multiplying rectangular matrices). I also refactored the entire project by adding comments, removing redundant/ugly code, adding new helper functions, etc. meaning it's now in a state I feel comfortable submitting (I would feel bad for whoever is grading my work otherwise).