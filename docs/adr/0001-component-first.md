# 0001. Organize by component

## Decision

Keep each instrument's platform directories, documentation, assets and test
vectors together. Put reusable instruments under `foundations/` and specialized
ones under `components/`. Create a directory when it has real content.

## Rationale

A change to the pressure dial can involve its face, scale examples and several
platform implementations. Keeping these files together makes the impact of a
change easier to review.

## Alternative

A top-level tree per platform makes framework-specific navigation easier but
scatters each instrument's examples and shared data across the repository.

## Consequences

Builds must select platform directories from several locations. A change to a
shared asset or vector needs checks on every platform that consumes it.
Current behavior stays in OpenSpec, with no second contract in the component.
