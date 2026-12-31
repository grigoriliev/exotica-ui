# ExoticaUI

**Beyond ordinary widgets.**

ExoticaUI is an open-source project for specialized GUI controls and instruments.
The goal is to let you add a single gauge to an application, bind it to a live
reading and style it with the tools your UI framework already provides.

**Project status — planning.** The repository contains the project plan and
OpenSpec configuration. There are no components to install or build yet.
The [first planned change](PROJECT_PLAN.md#phase-0-bootstrap) will set up the
Maven Wrapper and continuous integration for Java 25.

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

## Contributing

Start with the [project plan](PROJECT_PLAN.md) and the
[OpenSpec workflow](PROJECT_PLAN.md#working-with-openspec). With the OpenSpec CLI
installed, run these commands from the repository root to see work in progress
and existing capabilities.

```sh
openspec list
openspec list --specs
```

An empty list is expected before the first change. To suggest a feature,
describe the use case, affected platform and an example of the expected behavior.
For a gauge, a useful example gives the range, input reading and expected needle
position. Keep proposals focused so contributors can review them before coding.

Coding agents should also read [AGENTS.md](AGENTS.md).

## License

ExoticaUI is licensed under the [Apache License 2.0](LICENSE).
