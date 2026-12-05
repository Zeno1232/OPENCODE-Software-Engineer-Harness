# OPENCODE-Software-Engineer-Harness
Software Practices Project (2026/2027)  
A Java-based harness for the OpenCode agent, developed by Ari Domingos (fc65667) and Constança Carrega (fc57978)

An autonomous development harness designed to automate the software development of Java 21 projects: it creates, executes, validates, and fixes code safely by using an AI agent, OpenCode. It ensures code quality and test coverage before any repository integration.


## What does it do?

Automates the software development and bug-fixing lifecycle in Maven/Java projects through an isolated environment, where an autonomous agent implements features or resolves failures based on direct feedback from unit tests and code coverage metrics.


## Tech stack

- **Language:** Java 21 (Eclipse Temurin JDK Jammy)
- **Build & Dependencies:** Apache Maven
- **Testing & Coverage:** JUnit 5 and JaCoCo
- **Agent & Isolation:** OpenCode and Docker


## Architecture

The harness executes a sequential pipeline orchestrated by `HarnessPipeline` and triggered by `Cli`:

```text
Cli
 └── HarnessPipeline
      ├── prepareFreshDirectory   (ensures target folder is empty)
      ├── copyTemplate            (seeds project from templates/project)
      ├── CommandRunner ──> docker run ... opencode run "<prompt>"
      └── CommandRunner ──> docker run ... mvn -B verify
```

## Core components

- **Cli:** Entry point supporting both CLI arguments and interactive input.
- **HarnessPipeline:** Orchestrates directory validation, template copying, Docker command construction, and failure reporting.
- **CommandRunner / CommandSpec / CommandResult:** Process execution abstraction (ProcessBuilder) that merges stderr into stdout and captures exit codes.
- **templates/project:** Starter Maven project with pre-configured JUnit 5 tests and JaCoCo coverage gates.


## How to run

**Prerequisites**

- Java 21+ and Apache Maven
- Docker installed and running
- Git

**1. Build the docker image**

From the repository root, build the container image expected by the pipeline:

```bash
docker build -t opencode-harness:latest .
```

**2. Compile and execute the harness**

Compile the Java sources and run the CLI from the repository root:

```bash
mvn -q compile
java -cp target/classes harness.Cli "add a calculator with tests" ~/my-project
```

*(Alternatively, run java -cp target/classes harness.Cli without arguments for interactive mode)*

**3. Run harness unit tests**

To validate the harness itself:

```bash
mvn -B test
```

## Technical decisions

- **Docker isolation and bind mounting:** Both the AI agent execution (opencode run) and build verification (mvn -B verify) run inside ephemeral containers (--rm) with the target project mounted at /projeto. This prevents the agent from modifying host system files outside the target directory.
- **Host UID/GID mapping:** Although the image defaults to a non-root harnessuser, the pipeline dynamically passes --user <uid>:<gid> matching the owner of the generated project files. Combined with a writable /home/harnessuser directory in the image, this allows the container to write generated code back to the host without permission conflicts while reusing the pre-warmed .m2 Maven cache.
- **Fail-fast workspace validation:** prepareFreshDirectory aborts immediately if the target path is not empty, preventing accidental overwrites of existing projects.
- **Stream merging:** CommandRunner redirects stderr to stdout (redirectErrorStream(true)) so diagnostic outputs and compiler/test errors are captured chronologically in a single stream.

## Limitations

- **Relative template lookup:** The CLI resolves the starter template via the relative path templates/project. Consequently, the harness must be executed from the repository root and cannot be run as a standalone relocated JAR.
- **Docker snap /tmp restriction:** On Linux systems where Docker is installed via Snap, /tmp is isolated in a private namespace. Target project paths must reside under /home (e.g., ~/my-project) rather than /tmp.
- **Docker daemon permissions:** The host user executing the CLI must belong to the docker group (or run with sudo) to invoke container commands.
- **Single-pass verification loop:** The pipeline runs OpenCode once followed by a single mvn -B verify gate, reporting the failing step (opencode or mvn -B verify) on error rather than looping iteratively.
