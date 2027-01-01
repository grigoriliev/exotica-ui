# Tasks

## 1. Launch a modular radial preview

- [x] 1.1 Add the application POM, root aggregation, managed launch plugin, module descriptor and JavaFX entry point with a resizable radial preview. Run `./mvnw -pl :showcase-javafx -am package` and inspect the JAR with `jar --describe-module` for the expected requirements and qualified export.
- [x] 1.2 Bind the slider, enable the readout and release view bindings on shutdown. Add shown-stage JUnit tests on the JavaFX Application Thread for first launch, 0, 50 and 100 readings, accessible values and teardown. Check that startup failures fail the suite.
- [ ] 1.3 Document both wrapper launch sequences and the graphical session and reinstall prerequisites in the root README. Update the catalogue and ARCHITECTURE.md dependency diagram. Follow the Unix and Windows launch scenarios from fresh local repositories, checking one window and successful exit on close.

## 2. Edit the live range

- [x] 2.1 Parse drafts and validate a complete candidate scale. Run parameterized JUnit cases for signed decimals, exponents, empty and malformed fields, non-finite numbers, equal and reversed bounds, overflow and indistinguishable graduations.
- [x] 2.2 Add labeled editors, Apply and inline feedback. Use toolkit tests to verify drafts leave the preview unchanged, 25–75 retains 50, and moving to −100–0 then 2.5–7.5 selects the correct endpoints. Check slider bounds, raw and accessible values, needle and one scale replacement per valid commit.
- [x] 2.3 Test rejected edits in the view, continued slider operation and recovery from 10–5 to 10–40. Document decimal syntax, Apply and endpoint behavior in the usage instructions and replay the example.

## 3. Explore appearance, motion and examples

- [x] 3.1 Connect the animation toggle and light and dark dial selector. Test immediate accessible and numeric updates, disabling mid-travel, appearance changes after CSS, and preserved settings and live binding across resize and range edits.
- [x] 3.2 Exercise the named controls using only the keyboard. Manually compare wide and tall layouts at −50 on −100 to 0 in both themes. Record focus behavior, reachable controls, dial centering, proportions and continued motion after resizing.
- [x] 3.3 Add selectable examples and their imports and prerequisites. Compile and run the displayed statements in a JavaFX scene using only public APIs. Confirm source changes drive the reading and the configured scale and appearance are visible. Link the usage instructions to the radial guide and check local links.

## 4. Verify the reactor and CI

- [x] 4.1 Extend the GitHub Actions report check and workflow step to cover both modules. Update the README verification commands and CI description. Test the checker against passing reports and copies with each showcase suite missing or entirely skipped. Confirm failures identify the suite.
- [ ] 4.2 With JDK 25 and a display, check `./mvnw --version` for Java 25 and Maven 3.9.16. Before installing project artifacts in a fresh repository run `./mvnw clean verify`, `./mvnw -pl :showcase-javafx -am clean verify` and `./mvnw -pl :radial-gauge-javafx -am clean verify`. Check reactor membership, packaged JARs, executed suites and unattended exit. Repeat with `mvnw.cmd` on Windows.
- [x] 4.3 Install the radial library and run the radial README's modular and classpath examples outside the checkout. Check its JPMS descriptor, packaged CSS and the dependency tree of an isolated Maven consumer for independence from the showcase.
- [x] 4.4 Check Linux and Windows job logs for successful root builds and all four suite reports. Record outcomes and outstanding platform checks here. Run `openspec validate add-javafx-showcase --strict` and compare the scenario evidence with both deltas.

## Verification notes

### Linux desktop

- Launched with the documented install and run commands on Xvfb with Xfwm.
  One window opened. Alt+F4 closed it and Maven returned success.
- Focus started on Reading. Tab and Shift+Tab moved the focus ring through
  Minimum, Maximum, Apply, Theme, Animate needle and the selectable examples.
  Arrow keys adjusted the slider, Space activated Apply and the checkbox,
  and Space, arrows and Enter selected a theme. Replayed the README correction
  from 10–5 to 10–40 with the keyboard and retained 25.
- At −50 on −100 to 0, compared Light and Dark at 1120 × 460 and 760 × 810.
  The dial stayed circular and centered, fitting the shorter dimension. The
  hand stayed upright. After resizing, End changed the readout to 0 during
  travel and the hand settled at 135°. The side panel scrolled at short heights.
- Copied the examples via Ctrl+A and Ctrl+C. Compiled and ran the statements
  outside the checkout with the installed gauge and JavaFX. The dark face,
  −100 to 0 scale and live source changes from −50 to 0 were verified.

### Build and distribution

- Linux with Java 25.0.4, Maven 3.9.16 and a separate Maven repository
  containing cached third-party dependencies and no ExoticaUI artifacts.
  Root and showcase verification built the parent and both modular JARs.
  Radial-only verification excluded the showcase. All exited unattended.
- The showcase descriptor requires JavaFX Controls and the radial module
  and exports its entry package only to JavaFX Graphics. Running the toolkit
  suite without a display failed with an explicit startup error.
- The CI checker accepted all four reports and rejected copies with each
  showcase suite missing or entirely skipped, naming the affected suite.
- After installation, the modular and classpath radial examples both
  reported 6.5 bar at 40.5°. The JAR contained the default stylesheet and
  exported only the radial API. The isolated consumer tree contained the
  gauge and JavaFX Controls, Graphics and Base.
- Local documentation links and strict change validation passed.

### Review regressions

- Shown-stage tests confirmed that JavaFX exposes the control labels alongside
  the edited bounds, selected theme and full example text.
- Home and End reached both bounds exactly and arrow keys moved inward on
  0–29, 1–1.0000000000000111 and 10000000000000000–10000000000000100.
  Restoring 0–100 retained the fractional reading 0.29.
- After the fixes, the Linux root and showcase builds each passed 53 tests
  with all four reports accepted. The radial-only build passed 23 tests.
  No tests were skipped.

### GitHub Actions

[Run 53074220273](https://github.com/grigoriliev/exotica-ui/actions/runs/53074220273)
for commit `3778101` passed the root build on Linux (`ubuntu-latest`) and
Windows (`windows-latest`). The report checker confirmed 53 tests passed on
each platform across all four suites.

| Suite | Linux | Windows |
| --- | ---: | ---: |
| RadialScaleTest | 7 | 7 |
| RadialToolkitTest | 16 | 16 |
| RangeDraftTest | 19 | 19 |
| ShowcaseToolkitTest | 11 | 11 |

### Outstanding platform checks

Tasks 1.3 and 4.2 still need the Windows Command Prompt launch, close and
verification sequences on a Windows desktop.
