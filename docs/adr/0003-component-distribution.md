# 0003. Distribute components independently

## Decision

Publish one artifact per meaningful component per platform, initially versioned
together. Treat a reusable foundation as a public artifact when applications
can use it directly.

## Rationale

An application using only the radial gauge should be able to install just that
control. A pressure gauge can depend on the radial gauge without duplicating
its implementation or introducing a reverse dependency.

## Alternative

One library per platform simplifies installation for users of the whole
catalogue but brings unrelated controls and resources into small applications.

## Consequences

Check dependency trees and installed resources in isolated consumers. Keep the
showcase outside library dependencies. Extract shared modules only after reuse
is demonstrated. A future BOM can align versions and an optional bundle can
depend on individual artifacts without copying their code.
