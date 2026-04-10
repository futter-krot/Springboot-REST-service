# Distributed Geographic Information System and Routing API

## Project Overview
This project is a high-performance, spatial data processing system designed to manage and query large-scale OpenStreetMap (OSM) data. The system utilizes a distributed three-tier architecture, separating the client-facing REST API from the data processing engine. Key features include shortest-path routing, parallelized heatmap generation, and dynamic map tile rendering.

## Primary Contributions
As the lead developer and architect, I contributed approximately 60% of the total codebase. My work focused on the system's structural integrity, inter-service communication, and high-performance backend logic.

### System Architecture and Communication
*   **Distributed Design:** Architected the 3-tier system to separate concerns between the Spring Boot Middleware and the high-performance Java Backend engine.
*   **gRPC Implementation:** Engineered the communication layer using gRPC and Protocol Buffers. I implemented on-demand data streaming to ensure the system remained under strict 3GB RAM constraints, avoiding the overhead of transferring entire datasets at once.
*   **Error Handling and Middleware:** Developed a comprehensive error-handling framework, including global exception handlers in Spring Boot and custom logging to a persistent file system. I was responsible for the core Middleware logic, ensuring synchronized access for multithreaded stability.

### Backend Development and Data Management
*   **Post-Parsing Engine:** Designed and implemented all data containers and collection structures (including synchronized maps and lists) once the initial parsing was complete.
*   **Search and Query Logic:** Authored the core backend methods for spatial entity lookups, bounding box intersections, and radius-based searches.
*   **Ranking Algorithms:** Implemented the ranking logic for amenities, utilizing a weighted normalization formula (0.7 rating / 0.3 distance) and ensuring performance efficiency during large-scale sorts.

### Parallel Computing
*   **Multithreaded Heatmap Engine:** Built the `MultihreadingImpl` module to handle parallel processing of map cells. This involved dividing bounding boxes into a grid and using a thread pool to calculate amenity density concurrently, significantly reducing response times for complex visual requests.

### Bonus Task: High-Performance GPU Rendering
*   **GPU Renderer:** Independently developed a standalone 2D fractal renderer from scratch using LWJGL, OpenGL, and GLFW.
*   **Shader Programming:** Wrote custom GLSL Vertex and Fragment shaders to perform real-time, per-pixel mathematical computations for the Mandelbrot, Julia, and Burning Ship sets.
*   **Interface Logic:** Implemented the rendering loop, window management, and interactive zoom/pan controls with real-time performance measurement.

## Technical Stack
*   **Languages:** Java 17, GLSL (OpenGL Shading Language).
*   **Frameworks:** Spring Boot (Middleware), gRPC (Remote Procedure Call).
*   **Libraries:** GeoTools (GIS), Java Topology Suite (JTS), LWJGL (Lightweight Java Game Library).
*   **Concurrency:** Java ExecutorService, Concurrent Collections, Synchronized Blocks.
*   **Build Tools:** Maven.

## Engineering Challenges
*   **Resource Optimization:** A primary challenge was handling high-density spatial data within strict memory limits. I addressed this by moving away from traditional data duplication in favor of a gRPC-based "on-demand" model.
*   **Thread Safety:** To support the multithreading requirements of the project, I implemented synchronized access patterns throughout the backend and middleware to prevent race conditions during concurrent data modification and retrieval.
