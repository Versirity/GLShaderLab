# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

GLShaderLab is an Android learning project for OpenGL ES and shader programming. The project is structured to maintain multiple independent OpenGL rendering examples (triangles, squares, 3D shapes, etc.) that can be launched from a main menu activity.

## Build Commands

```bash
# Build debug APK
.\gradlew assembleDebug

# Build and install on connected device
.\gradlew installDebug

# Clean build
.\gradlew clean

# Run unit tests
.\gradlew test

# Run instrumented tests (requires device/emulator)
.\gradlew connectedAndroidTest
```

## Project Configuration

- **Language**: Java
- **Min SDK**: 34
- **Target SDK**: 36
- **Compile SDK**: 36
- **Java Version**: 11
- **Package**: com.example.glshaderlab

## Architecture Pattern

The project follows a sample-based architecture where:

1. **MainActivity** - Serves as the main menu/launcher with a list of OpenGL examples
2. **Sample Activities** - Each OpenGL example has its own Activity (e.g., TriangleActivity, CubeActivity)
3. **GLSurfaceView + Renderer** - Each sample uses GLSurfaceView with a custom Renderer class
4. **Shader Management** - Shader code (.glsl files) stored in assets/shaders/ directory
5. **Sample Models** - Data models in `samples/` package represent each example's metadata for the menu

### Recommended Package Structure

```
com.example.glshaderlab/
├── MainActivity.java                  # Main menu/launcher
├── models/
│   └── SampleItem.java               # Data model for sample list items
├── adapters/
│   └── SampleAdapter.java            # RecyclerView adapter for sample list
├── samples/
│   ├── triangle/
│   │   ├── TriangleActivity.java
│   │   └── TriangleRenderer.java
│   ├── square/
│   │   ├── SquareActivity.java
│   │   └── SquareRenderer.java
│   ├── cube/
│   │   ├── CubeActivity.java
│   │   └── CubeRenderer.java
│   └── ... (other samples)
└── utils/
    ├── ShaderHelper.java             # Shader compilation utilities
    ├── TextureHelper.java            # Texture loading utilities
    └── GeometryHelper.java           # Common geometry utilities
```

### Resources Structure

```
res/
├── layout/
│   ├── activity_main.xml             # RecyclerView for sample list
│   └── activity_gl_sample.xml        # Generic GLSurfaceView layout
├── values/
│   └── strings.xml                   # Sample names and descriptions
└── ... (standard Android resources)

assets/
└── shaders/
    ├── triangle_vertex.glsl
    ├── triangle_fragment.glsl
    ├── square_vertex.glsl
    └── ... (shader files for each sample)
```

## OpenGL ES Renderer Pattern

Each sample should follow this pattern:

1. **Activity** - Sets up GLSurfaceView and configures OpenGL ES version
2. **Renderer** - Implements `GLSurfaceView.Renderer` with:
   - `onSurfaceCreated()` - Initialize shaders, load resources
   - `onSurfaceChanged()` - Handle viewport changes
   - `onDrawFrame()` - Render the scene

## Adding New OpenGL Samples

When adding a new sample:

1. Create a new package under `samples/` with the sample name
2. Create Activity and Renderer classes in that package
3. Add shader files to `assets/shaders/` if needed
4. Register the activity in AndroidManifest.xml
5. Add the sample to the list in MainActivity

## Testing on Device

OpenGL ES requires physical device or emulator with GPU acceleration. Configure emulator with:
- Graphics: Hardware - GLES 3.0 or higher
- Use a system image with Google Play (better GPU support)

## Common OpenGL ES Utilities

The `utils/` package should contain reusable helpers:
- **ShaderHelper**: Compile and link GLSL shaders
- **TextureHelper**: Load textures from assets or resources
- **GeometryHelper**: Generate common shapes (cubes, spheres, etc.)