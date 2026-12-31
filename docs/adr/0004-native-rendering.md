# 0004. Render through native platform APIs

## Decision

Use each platform's rendering, styling and accessibility APIs. For JavaFX,
start with a control and skin using shapes, CSS and native animation. Generate
changing geometry in code and allow static artwork where useful.

## Rationale

An instrument needs to respond to layout, property binding and theme changes
in its host application. Native APIs let the host manage these interactions.

## Alternative

A common rendering engine or embedded browser could share drawing code, but
adds runtime dependencies and complicates focus, accessibility and lifecycle
integration.

## Consequences

Platforms will maintain separate rendering code. Verify geometry and readings
against shared cases and account for font and antialiasing differences in
visual checks. JavaFX skins must release listeners and animations on disposal.
