# Java build delta

## ADDED Requirements

### Requirement: JavaFX module verification
The root wrapper build and targeted `-pl :radial-gauge-javafx -am clean verify` build SHALL compile the radial library, execute its logic and toolkit tests and package its modular JAR with default styles. Checkout instructions SHALL describe the display and native prerequisites, both commands and what they verify on Unix and Windows.

#### Scenario: Verify a single control from the repository root
- **GIVEN** JDK 25, access to required downloads and a working display
- **WHEN** a contributor runs `./mvnw -pl :radial-gauge-javafx -am clean verify` or the equivalent `mvnw.cmd` command
- **THEN** the reactor builds the parent and radial module, both test groups run and the JAR contains its module descriptor and stylesheet

#### Scenario: Verify the full reactor
- **GIVEN** the same prerequisites on a clean checkout
- **WHEN** a contributor follows the updated root verification instructions
- **THEN** the build includes the module and reports executed logic and toolkit tests
- **AND** the instructions distinguish this result from running an external consumer

### Requirement: Toolkit coverage in continuous verification
On pushes and pull requests the Linux and Windows verification jobs SHALL provide a usable JavaFX display and execute the toolkit suite as part of the root wrapper build. A toolkit startup failure or missing toolkit run SHALL fail verification and identify the affected step.

#### Scenario: Hosted verification
- **GIVEN** a push or pull request with a passing gauge suite
- **WHEN** both verification jobs run
- **THEN** each job reports executed radial logic and toolkit tests including scene layout and skin replacement

#### Scenario: Unavailable display
- **GIVEN** a verification job in which JavaFX cannot initialize its display
- **WHEN** the toolkit suite starts
- **THEN** the job fails with a visible initialization error instead of silently skipping the suite

#### Scenario: Absent toolkit tests
- **GIVEN** a build that only discovers the radial logic tests
- **WHEN** the CI verification job checks the test results
- **THEN** the job fails and identifies the missing toolkit coverage
