# ExoticaUI

**Beyond ordinary widgets.**

ExoticaUI is an open-source project for specialized GUI controls and instruments.
The goal is to let you add a single gauge to an application, bind it to a live
reading and style it with the tools your UI framework already provides.

**Phase 1** — The [JavaFX radial gauge](foundations/radial-gauge/README.md)
and [interactive showcase](#run-the-javafx-showcase) are available from a local
build. The pressure control is planned.

## Verify a checkout

Install **JDK 25** and set `JAVA_HOME` to its installation directory. The
wrapper downloads Maven 3.9.16 and checks its SHA-256 digest. Allow access to
Maven Central on first use and whenever dependencies or plugins are missing
from the local cache. You can skip installing Maven and the JavaFX SDK.

JavaFX tests open temporary windows. Use a graphical session on Windows
or Linux. On headless Ubuntu 24.04 install the native libraries and a
virtual display with `sudo apt-get install xvfb xauth libgtk-3-0t64 libgl1 fonts-dejavu-core`.
Prefix each verification command with `xvfb-run -a` there.

Run these commands from the repository root on Unix.

```sh
./mvnw --version
./mvnw clean verify
./mvnw -pl :showcase-javafx -am clean verify
./mvnw -pl :radial-gauge-javafx -am clean verify
```

On Windows, use Command Prompt with Windows PowerShell available.

```bat
mvnw.cmd --version
mvnw.cmd clean verify
mvnw.cmd -pl :showcase-javafx -am clean verify
mvnw.cmd -pl :radial-gauge-javafx -am clean verify
```

Check that the version output shows Java 25 and Maven 3.9.16.
The [parent POM](pom.xml) manages JavaFX Controls 27.0.1.1 and JUnit Jupiter
6.1.3. The root build verifies the whole reactor. Targeting the showcase
also builds the parent and radial library. Targeting the radial gauge builds
only the parent and library. Each included module runs logic and toolkit tests
and produces a modular JAR. The radial JAR includes the default CSS.
Verification closes its test windows automatically.
[Independent consumption](foundations/radial-gauge/README.md) requires
a separate install and an application outside the checkout.

The [Java build workflow](.github/workflows/java-build.yml) runs on pushes
and pull requests. Linux and Windows jobs select JDK 25, cache Maven
dependencies, print the wrapper's version information and run the root build.
Both jobs check the Surefire reports for successful logic and toolkit runs
in each module. Check the failed step's log for the affected suite.

## Run the JavaFX showcase

Use the [checkout prerequisites](#verify-a-checkout) with an interactive
graphical session. From the repository root, install the parent and radial
library locally, then launch the application. Repeat the install after changing
the parent or library. The launch command builds only the showcase and loads
its dependencies from the Maven repository.

On Unix run

```sh
./mvnw -pl :radial-gauge-javafx -am clean install
./mvnw -pl :showcase-javafx javafx:run
```

In Windows Command Prompt run

```bat
mvnw.cmd -pl :radial-gauge-javafx -am clean install
mvnw.cmd -pl :showcase-javafx javafx:run
```

Move **Reading** with the arrow keys or drag the slider. Enter both bounds
as signed or unsigned decimals using a dot and an optional exponent. **Apply**
commits both together. The slider keeps the current reading when possible and
moves to the nearest endpoint otherwise.

Try **10** and **5**. After Apply, the error leaves the original scale active.
Move the slider to **25**, change the maximum to **4e1** and apply again.
The dial now reads 25 on a 10–40 scale. Toggle **Animate needle**, switch
**Theme** and resize the window to compare the same dial. Close it to exit.

Select and copy the Java examples in the side panel. See the
[radial guide](foundations/radial-gauge/README.md) for the Maven dependency,
module declaration, styling and sizing limits.

## First milestone

JavaFX is the first target. The plan calls for two independently usable controls
and a small application that demonstrates them together.

| Deliverable | Purpose |
| --- | --- |
| [RadialGauge](foundations/radial-gauge/README.md) | Map a reading to a needle position and customize the scale, labels and warning zones. |
| [PressureGauge](PROJECT_PLAN.md#phase-2-pressure-gauge) | Use the same scale with an industrial dial and a default range of 0–10 bar. |
| [JavaFX showcase](#run-the-javafx-showcase) | Adjust the radial range and reading, resize the dial and compare themes and motion. |

The [roadmap](PROJECT_PLAN.md#later-phases) also covers an analog VU meter,
Web Components and Compose Multiplatform. Each platform will use native rendering
and share behavioral specifications so that readings stay consistent.

### JavaFX radial gauge

[![Light and dark radial gauges showing 6.5 bar](foundations/radial-gauge/preview.png)](foundations/radial-gauge/README.md)

[Install the gauge and try the example](foundations/radial-gauge/README.md#install-locally).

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
