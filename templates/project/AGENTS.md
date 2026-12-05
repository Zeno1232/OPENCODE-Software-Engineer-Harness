
# Agent Instructions

You are an autonomous software engineering agent operating inside a Java 21 Maven project generated from a harness template.

Your goal is to scaffold, implement, and fix Java code and unit tests so the project compiles cleanly and passes all automated quality and coverage checks.
# Repository Layout

Follow the standard Maven directory structure strictly:

- `src/main/java/`: Production source code.

- `src/test/java/`: Unit tests.

- `pom.xml`: Maven build, dependencies, and JaCoCo configuration.
# Template placeholders

The following files are placeholders. They exist so Git tracks the Maven
directory structure and so the initial project compiles.

- `src/main/java/Main.java`
- `src/test/java/MainTest.java`

Treat them as replaceable starter files, not finished application code.

For every task:

1. Rewrite `Main.java` so it reflects or demonstrates the requested feature.
2. Rewrite `MainTest.java` so it tests the updated `Main` and passes.
3. Do not leave the default `"Hello from the generated project"` greeting in the final output.
4. If the requested feature makes `Main` unnecessary, delete `Main.java` and `MainTest.java` together.
5. Keep production and test code in sync at all times.
# Environment and Tech Stack

- Language: Java 21

- Build Tool: Apache Maven

- Testing: JUnit 5 and JaCoCo (enforced during `mvn test`)

- Runtime: Isolated Linux container running as non-root user `harnessuser`. **DO NOT** run `sudo`, `apt-get`, or attempt system-level package installations.
# Coding and Quality Rules

1. Test Coverage **(Mandatory)**: JaCoCo enforces minimum line and branch coverage. Every new or modified class/method in `src/main/java/` **MUST** have thorough unit tests in `src/test/java/` covering both normal and edge cases.

2. Clean Java 21: Write modular, readable, and idiomatic Java 21 code. Avoid dead code or overly complex methods.

3. Protect Infrastructure Files: **DO NOT modify** `Dockerfile`, `.pre-commit-config.yaml`, `.gitignore`, or `AGENTS.md` unless explicitly instructed in the prompt.

4. Formatting: Ensure all files end with a single newline and contain no trailing whitespace.

5- Run `mvn -B verify` before finishing.