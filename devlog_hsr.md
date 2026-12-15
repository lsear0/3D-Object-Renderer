Entry 1 - 12/11

Today I implemented basic hidden surface removal. The program gets the normalized vector for each triangle and checks if it points towards the camera. If not, it doesn't draw the triangle.

This is a big part of the project already done, but there's still a lot to do. My next goal is to add some kind of function to fill in triangles with a color so that the program displays solid objects rather than wireframes. After that, I'd like to add some simple lighting/shading.


Entry 2 - 12/12

Today I began implementing the fillTriangle method, which fills a triangle on screen with a solid color. I updated the Triangle class to have an optional color field, which will be useful in the future since we don't want to draw every face in a mesh with the same color.

This is the first step to moving from wireframes to solid meshes. I hope to finish the implementation tomorrow. After that, I'll work on some basic shading and finish my hidden surface removal implementation.


Entry 3 - 12/14

Today I finished implementing the fillTriangle method, so meshes are now displayed as solid objects rather than wireframes.

I also went ahead and added basic shading, assigning each triangle a greyscale color depending on the dot product of that triangle's normal and the light source. A triangle more directly in line with the light source has a lighter color, while a triangle less directly in line has a darker color.

The cube finally looks like a proper solid object now. However, I still have to finish my hidden surface removal implementation. Currently, it only avoids drawing faces that point away from the camera (see Entry 1). However, if there are two separate faces that both point towards the camera, with one hiding behind the other, it will still attempt to draw both.