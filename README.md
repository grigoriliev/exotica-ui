# ExoticaUI

**Beyond ordinary widgets.**

ExoticaUI is an open-source project for specialized GUI controls and instruments.
The goal is to let you add a single gauge to an application, bind it to a live
reading and style it with the tools your UI framework already provides.

**Project status — build bootstrap.** The Maven parent and wrapper are ready
for [Phase 0 review](PROJECT_PLAN.md#phase-0-bootstrap). There are no controls
to install or showcase to launch yet.

## Verify a checkout

Install **JDK 25** and set `JAVA_HOME` to its installation directory. The
wrapper downloads Maven 3.9.16 and checks its SHA-256 digest. Allow access to
Maven Central on first use and whenever dependencies or plugins are missing
from the local cache. You can skip installing Maven and the JavaFX SDK.

Run these commands from the repository root on Unix.

```sh
./mvnw --version
./mvnw clean verify
```

On Windows, use Command Prompt with Windows PowerShell available.

```bat
mvnw.cmd --version
mvnw.cmd clean verify
```

Check that the version output shows Java 25 and Maven 3.9.16. The compiler
release setting alone cannot detect an older JDK when there are no sources.
The [parent POM](pom.xml) manages JavaFX Controls 27.0.1.1 and JUnit Jupiter
6.1.3 for future modules. A successful build verifies the wrapper and parent
setup only. Compilation, toolkit tests and resource packaging need real modules.

The [Java build workflow](.github/workflows/java-build.yml) runs on pushes
and pull requests. Linux and Windows jobs select JDK 25, cache Maven
dependencies, print the wrapper's version information and run the commands
above. Check the failed step's log if a job fails.

## First milestone

JavaFX is the first target. The plan calls for two independently usable controls
and a small application that demonstrates them together.

| Planned deliverable | What you'll be able to do |
| --- | --- |
| [RadialGauge](PROJECT_PLAN.md#phase-1-radial-gauge) | Map a reading to a needle position and customize the scale, labels and warning zones. |
| [PressureGauge](PROJECT_PLAN.md#phase-2-pressure-gauge) | Use the same scale with an industrial dial and a default range of 0–10 bar. |
| [JavaFX showcase](PROJECT_PLAN.md#milestone-acceptance) | Adjust live readings, resize the controls and try different themes and animation settings. |

The [roadmap](PROJECT_PLAN.md#later-phases) also covers an analog VU meter,
Web Components and Compose Multiplatform. Each platform will use native rendering
and share behavioral specifications so that readings stay consistent.

### Industrial pressure gauge preview

<a href="components/pressure-gauge/README.md"><img src="components/pressure-gauge/assets/industrial/industrial-gauge.svg" width="240" alt="Industrial dial at 0 bar with a black enamel rim and ivory face"></a>

The [pressure gauge artwork](components/pressure-gauge/README.md) is a standalone
SVG. Explore the dial design and try different needle positions while the JavaFX
control is still planned.

## Contributing

Start with the [architecture](ARCHITECTURE.md), [project plan](PROJECT_PLAN.md) and the
[OpenSpec workflow](PROJECT_PLAN.md#working-with-openspec). With the OpenSpec CLI
installed, run these commands from the repository root to see work in progress
and existing capabilities.

```sh
openspec list
openspec list --specs
```

Review the proposal, spec changes, design and tasks together before implementing.
Run `openspec validate <change> --strict` with the change name and check the
scenarios before archiving. To suggest a feature,
describe the use case, affected platform and an example of the expected behavior.
For a gauge, a useful example gives the range, input reading and expected needle
position. Keep proposals focused so contributors can review them before coding.

For a new instrument or appearance, follow the
[instrument documentation guide](docs/instrument-documentation.md).
Coding agents should also read [AGENTS.md](AGENTS.md).

## License

ExoticaUI is licensed under the [Apache License 2.0](LICENSE).
See the [pressure gauge artwork credits](components/pressure-gauge/assets/ATTRIBUTION.md)
for the source photograph and its CC BY 4.0 attribution.
