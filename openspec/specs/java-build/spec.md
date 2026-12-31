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
