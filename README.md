# OPENCODE-Software-Engineer-Harness
Software Practices Project (2026/2027)
A Java-based harness for the OpenCode agent, developed by Ari Domingos (fc65667) and Constança Carrega (fc57978)

An autonomous development harness designed to automate the software development of Java 21 projects: it creates, executes, validates and fixes code safely by using an AI agent, OpenCode. It ensures code quality and test coverage before any repository integration.

## What does it do?

Automate the software development and bug-fixing lifecycle in Maven/Java projects through an isolated environment, where an autonomous agent implements features or resolves failures based on direct feedback from unit tests and code coverage metrics.

## What does it use?

* **Language:** Java 21 Eclipse Temurin JDK Jammy
* **Build and dependency:** Apache Maven
* **Testing and coverage:** JUnit 5 and JaCoCo
* **Agent:** OpenCode

## How to run it

**You'll need:**
* Docker installed and running
* Git

**From the repository root, run:**
```bash
docker build -t java-opencode-harness .
docker run --rm -it java-opencode-harness
```