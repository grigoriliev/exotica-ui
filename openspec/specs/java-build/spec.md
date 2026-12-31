# java-build Specification

## Purpose

Give contributors a repeatable way to verify a clean Java checkout locally and interpret the corresponding GitHub Actions result.

## Requirements

### Requirement: Clean checkout verification

The repository SHALL provide Unix and Windows wrappers that run the same pinned Maven version on JDK 25 without a system Maven installation.

#### Scenario: First run on Unix

- **GIVEN** a clean Unix checkout with JDK 25, access to downloads and no system Maven or cached distribution
- **WHEN** a contributor runs `./mvnw clean verify` from the root
- **THEN** the wrapper runs without a manual permission change, obtains the configured Maven distribution and exits successfully

#### Scenario: First run on Windows

- **GIVEN** a clean Windows checkout with JDK 25, access to downloads and no system Maven or cached distribution
- **WHEN** a contributor runs `mvnw.cmd clean verify` in Command Prompt from the root
- **THEN** the wrapper obtains the same Maven version as on Unix and exits successfully

#### Scenario: Unavailable distribution

- **GIVEN** the configured distribution is absent from the wrapper cache and cannot be downloaded
- **WHEN** a contributor runs the wrapper to verify the checkout
- **THEN** the command reports the download failure and exits with a nonzero status

### Requirement: Contributor build instructions

The repository SHALL document the supported JDK and JavaFX versions, prerequisites, wrapper commands and scope of verification.

#### Scenario: Interpreting a successful bootstrap

- **GIVEN** the root parent is the only project in the build
- **WHEN** a contributor follows the setup instructions
- **THEN** they can identify the required JDK, managed JavaFX version, first-run downloads and command for their platform
- **AND** the instructions explain that success verifies setup only and leaves compilation, toolkit tests and resource packaging unverified

### Requirement: Continuous verification

GitHub Actions SHALL check out the project, select JDK 25, enable Maven dependency caching and run `./mvnw clean verify` from the root on pushes and pull requests, reporting the outcome.

#### Scenario: Build without a cache hit

- **GIVEN** a push with a valid build and no matching Maven cache
- **WHEN** the verification job runs with access to downloads
- **THEN** the logs show JDK 25 and the root wrapper command succeeds without a prepopulated cache

#### Scenario: Failed verification

- **GIVEN** a pull request for which the wrapper command exits with a nonzero status
- **WHEN** the verification job finishes
- **THEN** GitHub Actions marks the job as failed and exposes the failing step and its output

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
