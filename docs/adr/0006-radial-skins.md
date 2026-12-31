# 0006. Extend the radial control through JavaFX skins

## Decision

Allow subclasses to override `createDefaultSkin()`. The control owns validation,
binding, accessibility, sizing and needle motion. Skins compose native shapes
using immutable scale ticks and a public `RadialDial` in 1000 logical units.
Keep the default skin in an unexported package.

## Rationale

A preset can change the range but cannot supply paired graduations and
synchronized hand and shadow artwork. A wrapper would need to forward each
property and coordinate two control lifecycles.

## Consequences

The angle convention, pivot, placement and disposal behavior are public API.
Each skin installs its own root in `install()`, then detaches that root,
closes its dial and releases its listeners in `dispose()`. Application bindings
stay with the control. External skins can depend on the radial module alone.
