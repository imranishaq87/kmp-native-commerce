# 01. Project governance and architecture foundation

**Date:** 2026-12-23
**Status:** blocked
**Parent:** foundation

## Objective

Establish the engineering governance, architecture, documentation, and roadmap before any application code is written.

## Scope

In scope: repository audit, `AGENTS.md`, architecture docs, ADRs, standards, task tracker, handover.

Out of scope: Gradle modules, screens, dependencies, commits, and Task 002.

## Dependencies

None. This is the first task.

## Acceptance criteria

- Given the repository, when the audit is recorded, then branch, remote, and existing files are named from the actual Git state.
- Given the blueprint, when a senior engineer reads it, then module boundaries, MVI, design tokens, mapping, security, testing, and the next task are specified without relying on unstated assumptions.
- Given a proposed library choice, when its ADR is still `Proposed`, then no implementation of that library is started.
- Given this task, when the owner has not approved the blueprint, then status stays `blocked`.

## Files and modules

Documentation only: `AGENTS.md`, `README.md`, `.gitignore`, and `docs/`. No Gradle module.

## Tests required

None. There is no build. Do not record a test run that did not happen.

## Completion

The owner approved Task 001 on 2026-12-23 and accepted the library defaults. This file stays until the tracker is cleaned after review.
