# Working on ExoticaUI

These instructions apply throughout the repository.

## Start with the requested scope

- Check `git status --short` and inspect the relevant files. Preserve unrelated work.
- Read [PROJECT_PLAN.md](PROJECT_PLAN.md) for priorities and
  [openspec/config.yaml](openspec/config.yaml) for project and artifact conventions.
  Consult [ARCHITECTURE.md](ARCHITECTURE.md) and the linked decision records.
- Treat the roadmap as planned work. Check the checkout before assuming a module,
  command or API exists. Keep [README.md](README.md) accurate about what works today.
- For documentation edits that leave behavior unchanged, update the relevant
  documents directly unless the user requests a proposal. A change to a supported
  build command or CI guarantee affects contributors and belongs in a spec.

## Work on one OpenSpec change at a time

1. Run `openspec list` and `openspec list --specs`. Read relevant active changes
   and current contracts in `openspec/specs/<capability>/spec.md` before proposing
   new work. Reuse existing capability paths.
2. Follow the [OpenSpec workflow](PROJECT_PLAN.md#working-with-openspec). Keep the
   proposal, delta specs, design and tasks in `openspec/changes/<change>/`. Separate
   shared behavior from platform-specific contracts. Keep implementation details
   in the design unless consumers depend on them.
3. For a proposal request, run `openspec validate <change> --strict` and stop for
   review. For implementation, check `openspec status --change <change>` and
   `openspec instructions apply --change <change>`. Follow the reviewed scope and
   mark tasks complete only after their checks pass.
4. When archiving a verified change, review the merged specs and run
   `openspec validate --all --strict`. Keep task progress in the change's `tasks.md`.

**Phase 0 boundary.** The [bootstrap](PROJECT_PLAN.md#phase-0-bootstrap) covers the
Java 25 Maven build, CI and documentation. Leave controls, showcase code and empty
modules out of bootstrap. Stop after Phase 0 for review before starting Phase 1.

## Implementation and verification

- Keep implementations, assets and test vectors together by component. Use native
  rendering and platform APIs. Extract shared code when actual reuse justifies it.
  Libraries must remain usable without the showcase or unrelated controls.
- For documentation, check local links, examples and consistency with the files
  and commands available in the checkout.
- Follow the [checkout instructions](README.md#verify-a-checkout). Set `JAVA_HOME`
  to JDK 25 and allow Maven Central downloads on cache misses. The parent manages
  JavaFX Controls 27.0.1.1. Check for Java 25 and Maven 3.9.16 with `./mvnw --version`
  and run `./mvnw clean verify` from the root. In Windows Command Prompt use
  `mvnw.cmd --version` and `mvnw.cmd clean verify`.
- A parent-only build verifies setup only. Compilation, toolkit tests and resource
  packaging need real modules. Once present, also run
  `./mvnw -pl :<artifactId> -am clean verify` for each affected module with its
  actual artifact ID.
- Match changed scenarios to tests or explicit manual checks. Use JUnit for
  logic and the JavaFX Application Thread for toolkit operations. Check packaging
  changes with an isolated consumer outside the checkout.
- Report what changed, which checks ran, their outcomes and any unverified work.
  Distinguish OpenSpec validation from build and test results.
