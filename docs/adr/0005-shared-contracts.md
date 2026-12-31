# 0005. Keep behavior contracts language independent

## Decision

Specify instrument semantics once in OpenSpec. Give each platform a separate
capability for its public APIs and lifecycle. Derive shared JSON test vectors
from concrete scenarios as implementations arrive.

## Rationale

For a given range and reading, every implementation should agree on the needle
position. How a user binds the reading depends on the platform.

## Alternatives

Independent platform specifications could disagree on boundary cases. Sharing
the Java implementation as the contract would couple other platforms to JVM
types and conventions.

## Consequences

Review shared scenario changes across all affected platforms. Each platform
needs a test adapter for the same vectors and its own integration tests.
Vectors illustrate the contract. Change the OpenSpec requirements first when
the intended behavior changes.
