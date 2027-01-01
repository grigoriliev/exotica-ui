# Spec Delta

## ADDED Requirements

### Requirement: Showcase reactor verification
The root build and targeted `-pl :showcase-javafx -am clean verify` build SHALL compile and package the showcase and its radial dependency, run their logic and toolkit tests and finish without user interaction. The radial-only build SHALL remain independent. Checkout instructions SHALL document the build scopes and commands for both wrappers.

#### Scenario: Verify the application
- **GIVEN** a clean checkout with the documented JavaFX verification prerequisites and no locally installed ExoticaUI artifacts
- **WHEN** a contributor runs the root verification or `./mvnw -pl :showcase-javafx -am clean verify` or its Windows equivalent
- **THEN** the parent, radial gauge and showcase build successfully, both modules report logic and toolkit executions and no interactive application remains open

#### Scenario: Verify only the library
- **GIVEN** the same checkout prerequisites
- **WHEN** a contributor runs `./mvnw -pl :radial-gauge-javafx -am clean verify` or its Windows equivalent
- **THEN** the reactor builds the parent and radial library without building or resolving the showcase

### Requirement: Desktop showcase launch
The repository SHALL document and support launching the showcase from the root with JDK 25, a graphical session, download access and the repository wrappers. The instructions SHALL include the local installation prerequisite and when to repeat it.

#### Scenario: Launch from Unix
- **GIVEN** the desktop prerequisites and no installed project artifacts
- **WHEN** the developer runs `./mvnw -pl :radial-gauge-javafx -am clean install` followed by `./mvnw -pl :showcase-javafx javafx:run`
- **THEN** one interactive showcase window opens and closing it returns a successful exit status

#### Scenario: Launch from Windows Command Prompt
- **GIVEN** the desktop prerequisites and no installed project artifacts
- **WHEN** the developer runs `mvnw.cmd -pl :radial-gauge-javafx -am clean install` followed by `mvnw.cmd -pl :showcase-javafx javafx:run`
- **THEN** one interactive showcase window opens and closing it returns a successful exit status

### Requirement: Continuous showcase coverage
The Linux and Windows verification jobs SHALL check that both showcase logic and toolkit suites execute successfully on pushes and pull requests in addition to the radial suites.

#### Scenario: Both modules run their suites in CI
- **GIVEN** a passing push or pull request build
- **WHEN** the Linux and Windows jobs check test results
- **THEN** each job reports executed logic and toolkit tests separately for the radial gauge and showcase

#### Scenario: Missing coverage despite a successful Maven exit
- **GIVEN** the radial suites pass but either showcase suite has no report or all its tests are skipped
- **WHEN** a verification job checks coverage
- **THEN** the job fails and identifies the missing showcase suite
