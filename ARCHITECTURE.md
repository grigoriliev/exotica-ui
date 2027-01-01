# ExoticaUI architecture

## What exists today

The [root POM](pom.xml) is the Java parent and aggregation point. It builds the
[radial gauge](foundations/radial-gauge/javafx/pom.xml) and the
[JavaFX showcase](showcase/javafx/pom.xml). It sets release 25, UTF-8,
lifecycle and JavaFX launch plugin versions and Surefire module-path defaults.
Dependency management supplies JavaFX Controls
and JUnit versions when a child declares those dependencies.

The [wrapper configuration](.mvn/wrapper/maven-wrapper.properties) pins Maven
and its checksum for both launchers. The [CI workflow](.github/workflows/java-build.yml)
runs the root build from the [checkout instructions](README.md#verify-a-checkout).
The Linux job uses GTK and Xvfb and Windows uses the hosted desktop.
Both check for executed logic and toolkit suites in each module.
Independent consumer checks use the installed modular JAR and its stylesheet
outside the source tree.

See [AGENTS.md](AGENTS.md) for repository checks and the
[OpenSpec workflow](PROJECT_PLAN.md#working-with-openspec) for the path from
a proposed change to an accepted contract.

## JavaFX dependencies

Each arrow means “depends on”. The application uses the exported gauge API
and JavaFX Controls. Only its entry package is exported to JavaFX Graphics.

```text
showcase/javafx/  →  foundations/radial-gauge/javafx/
```

The [roadmap](PROJECT_PLAN.md#roadmap) adds a second path in Phase 2.

```text
showcase/javafx/  →  components/pressure-gauge/javafx/  →  foundations/radial-gauge/javafx/
```

The radial gauge is usable directly. It owns the reusable scale and
rendering behavior. The pressure gauge will specialize it. Neither library
depends on the showcase. Keep dependencies acyclic and introduce shared
core modules only when multiple consumers need them.

JavaFX libraries use JPMS, export only public packages and avoid split
packages. Use `requires transitive` when a dependency's types appear in the
public API and consumers need readability. Keep skin internals private.
Run toolkit work on the JavaFX Application Thread.

Store assets and shared test vectors beside the instrument's platform
directories. Package assets into each artifact and check resource loading
outside the source tree. Verify shared behavior with the same input cases
on every platform.

## Decision records

1. [Organize by component](docs/adr/0001-component-first.md)
2. [Use each platform's build tools](docs/adr/0002-hybrid-builds.md)
3. [Distribute components independently](docs/adr/0003-component-distribution.md)
4. [Render through native platform APIs](docs/adr/0004-native-rendering.md)
5. [Keep behavior contracts language independent](docs/adr/0005-shared-contracts.md)
6. [Extend the radial control through JavaFX skins](docs/adr/0006-radial-skins.md)
