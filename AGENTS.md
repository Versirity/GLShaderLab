# Repository Guidelines
## Project Overview
GLShaderLab is an Android learning project for OpenGL ES and shader programming. The project is structured to maintain multiple independent OpenGL rendering examples (triangles, squares, 3D shapes, etc.) that can be launched from a main menu activity.
## Project Structure & Module Organization
- Single Android app module in `app`; shared Gradle config at `build.gradle.kts`, `settings.gradle.kts`, and `gradle/libs.versions.toml`.
- Primary code lives in `app/src/main/java/com/example/glshaderlab`: `samples/<topic>` holds each demo’s `Activity` + `Renderer`, `utils` contains shared GL helpers (`ShaderHelper`, `TextureHelper`), and `adapters`/`models` drive the sample list.
- UI resources sit in `app/src/main/res` (`activity_main.xml`, `list_item_sample.xml`, themes, icons); OpenGL assets live in `app/src/main/assets`, with shaders grouped by sample (`shaders/triangle`, `shaders/cube`, etc.) and textures alongside (`p0519_m.jpg`).
- Tests: JVM unit tests in `app/src/test/java`, device tests in `app/src/androidTest/java`.

## Build, Test, and Development Commands
- Run from repo root with the wrapper: `./gradlew assembleDebug` (build debug APK), `./gradlew installDebug` (push to connected device/emulator).
- Quality gates: `./gradlew test` for JVM tests, `./gradlew connectedAndroidTest` for instrumentation (requires device), `./gradlew lint` for Android lint/static checks.
- Clean intermediates when needed: `./gradlew clean`.

## Coding Style & Naming Conventions
- Java 11, AndroidX-first. Use 4-space indentation and descriptive camelCase identifiers; classes remain PascalCase.
- Activities end with `Activity`; renderers end with `Renderer`. Place sample-specific code under `samples/<topic>` and keep shared utilities in `utils`.
- Resource names follow Android lower_snake_case (`activity_main`, `sample_name` ids). Shader folders mirror sample names and typically use `vertex.glsl` / `fragment.glsl` (add extra stage files with clear suffixes).
- Keep GLSurfaceView setup minimal in Activities; push GL state, buffer setup, and shader logic into the renderer and helpers (`ShaderHelper`, `TextureHelper`).

## Testing Guidelines
- Frameworks: JUnit 4 for JVM tests, AndroidX Test Runner + Espresso/JUnit extensions for device tests.
- Place pure logic or math helpers in `app/src/test/java` and name classes `*Test`; use `*InstrumentedTest` under `app/src/androidTest/java` for GL integration or asset-loading checks.
- Keep tests deterministic: avoid device-only GPU assertions in unit tests; prefer instrumentation for rendering flows and include minimal sanity assertions.

## Commit & Pull Request Guidelines
- Follow the existing conventional style (`feat: ...`, `fix: ...`, `docs: ...`); keep summaries short, imperative, and scoped (Chinese or English summaries are both acceptable).
- PRs should note the feature/issue, list the main code paths touched, include commands executed (`test`, `connectedAndroidTest`, `lint`), and attach screenshots or screen recordings for UI or visual output changes.
- When adding a sample, mention the new Activity/Renderer pair, shader asset paths, and the entry added to `MainActivity#initSamples` so reviewers can reproduce quickly.

## Adding a New Sample (repo-specific)
1) Create `app/src/main/java/com/example/glshaderlab/samples/<topic>/<Topic>Activity.java` and `<Topic>Renderer.java`; keep the Activity to GLSurfaceView wiring and GL version checks.  
2) Add shaders under `app/src/main/assets/shaders/<topic>/` (e.g., `vertex.glsl`, `fragment.glsl`, plus any compute/post-process files).  
3) Place textures or other assets in `app/src/main/assets` or a subfolder under the sample; use lowercase filenames.  
4) Register the sample in `MainActivity#initSamples` by adding a `SampleItem` with a concise name/description and the Activity class so it appears in the launcher list.  
5) Verify on a device/emulator that meets the required GLES level (current minSdk 34, targetSdk 36) and rerun `lint` + relevant tests.
