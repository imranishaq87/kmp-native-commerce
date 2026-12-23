# 0004. Split each feature into layer modules

**Status:** Accepted

## Context

Packages inside one Gradle module cannot stop a presenter from compiling against a repository implementation. The project requires that dependency direction to be explicit and mechanical.

## Decision

When a bounded context is built, it is created as `:model`, `:api`, `:domain`, `:data`, and `:presenter` modules, plus a platform UI module. Layers are not added as empty projects before that task. `:bootstrap` is the only production module that depends on `:data`.

## Consequences

The full inventory is large and is created phase by phase. A presenter test classpath has no Ktor or SQLDelight type. The cost is more Gradle configuration, which convention plugins in the skeleton task are there to keep uniform.
