# AGENTS.md

Mythic Villages is a Fabric mod for Minecraft 1.21.1 (Java 21) that adds cultural villages, each with its own trades, custom items and mythic creature. It answers https://peon.gg/requests/335.

## Commands

```sh
./gradlew spotlessApply   # format Java sources
./gradlew spotlessCheck build   # gate: format, compile with -Xlint:all -Werror, unit tests, jar in build/libs
./gradlew runGametest     # headless server game tests
./gradlew runClient       # the game with the mod loaded
```

## Release

Set `version` in `gradle.properties`, move the `## [Unreleased]` notes under a dated `## [x.y.z]` heading in CHANGELOG.md, merge, then push a signed tag: `git tag -s vx.y.z -m vx.y.z && git push origin vx.y.z`. `release.yml` builds the jar, publishes the GitHub release and uploads to CurseForge with `mc-publish`. The CurseForge project id is a TODO in `release.yml`; the description is `docs/curseforge.md`, pasted by hand in Markdown mode after it changes.

## Conventions

- Common code (`src/main`) never imports client classes; client-only code lives in `src/client`.
- Every culture is a `Culture` entry plus data files under `data/mythicvillages/` and assets under `assets/mythicvillages/`.
- Every tunable value has a default; the mod works with no config file present.
- Every user-facing change adds a bullet under `## [Unreleased]` in CHANGELOG.md.

## Standards

- `repo-standards`: the RS-* requirements every cjber repo meets; its `audit.py` checks this repo.
