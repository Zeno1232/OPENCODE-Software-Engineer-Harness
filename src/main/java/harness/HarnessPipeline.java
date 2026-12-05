package harness;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class HarnessPipeline {

    // Default Docker image name if none is passed to the constructor
    private static final String DEFAULT_IMAGE = "opencode-harness:latest";
    // Directory inside the container where the host project folder is mounted
    private static final String CONTAINER_WORKDIR = "/projeto";

    // Abstraction that executes external commands (e.g., via ProcessBuilder or a test double)
    private final CommandRunner runner;
    // Source directory containing starter files copied into each new project
    private final Path templateDir;
    // Docker image used to run OpenCode and Maven
    private final String imageName;

    // Delegates to the full constructor using DEFAULT_IMAGE
    public HarnessPipeline(CommandRunner runner, Path templateDir) {
        this(runner, templateDir, DEFAULT_IMAGE);
    }

    // Validates dependencies and configuration upfront (fail-fast)
    public HarnessPipeline(CommandRunner runner, Path templateDir, String imageName) {
        // Reject a missing CommandRunner immediately
        if (runner == null) {
            throw new IllegalArgumentException("runner cannot be null");
        }
        // Ensure templateDir points to an existing directory on disk
        if (templateDir == null || !Files.isDirectory(templateDir)) {
            throw new IllegalArgumentException("templateDir must be an existing directory: " + templateDir);
        }
        // Ensure the Docker image name is non-empty
        if (imageName == null || imageName.isBlank()) {
            throw new IllegalArgumentException("imageName cannot be blank");
        }
        // Store validated dependencies
        this.runner = runner;
        this.templateDir = templateDir;
        this.imageName = imageName;
    }

    // Runs the full pipeline: prepare directory -> copy template -> run OpenCode -> run Maven verify
    public HarnessPipelineResult run(Path projectDir, String prompt) throws IOException {
        // Fail fast if target project directory path is null
        if (projectDir == null) {
            throw new IllegalArgumentException("projectDir cannot be null");
        }
        // Fail fast if there is no prompt for OpenCode
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("prompt cannot be blank");
        }

        // Create projectDir if needed and verify it is empty before touching anything
        prepareFreshDirectory(projectDir);
        // Copy starter template files and folders into the empty projectDir
        copyTemplate(templateDir, projectDir);

        // Convert to a clean absolute path so Docker bind-mounting works reliably
        Path absProjectDir = projectDir.toAbsolutePath().normalize();

        // Execute OpenCode in a container to generate/update project code and tests
        CommandResult agentResult = runAgent(absProjectDir, prompt);
        // Stop immediately if OpenCode fails so Maven doesn't run on a broken agent step
        if (agentResult.exitCode() != 0) {
            return new HarnessPipelineResult(false, "opencode", agentResult);
        }

        // Execute Maven verification in a fresh container against the updated project
        CommandResult verifyResult = runVerify(absProjectDir);
        // Return a failed result if compilation, tests, or verification checks fail
        if (verifyResult.exitCode() != 0) {
            return new HarnessPipelineResult(false, "mvn -B verify", verifyResult);
        }

        // Both container steps succeeded with exit code 0
        return new HarnessPipelineResult(true, "completed", verifyResult);
    }

    // Creates projectDir if missing and throws if any file or folder is already inside
    private void prepareFreshDirectory(Path projectDir) throws IOException {
        // Create missing parent/target directories
        Files.createDirectories(projectDir);
        // Open a directory stream and close it automatically via try-with-resources
        try (Stream<Path> entries = Files.list(projectDir)) {
            // Fail if at least one entry already exists in projectDir
            if (entries.findAny().isPresent()) {
                throw new IllegalStateException("Target directory is not empty: " + projectDir);
            }
        }
    }

    // Recursively copies all subdirectories and files from source into target
    private void copyTemplate(Path source, Path target) throws IOException {
        // Walk the full directory tree starting at source
        try (Stream<Path> walk = Files.walk(source)) {
            walk.forEach(srcPath -> {
                try {
                    // Map source path onto target while preserving relative structure
                    Path destPath = target.resolve(source.relativize(srcPath));
                    // Create directory in target or copy file from source
                    if (Files.isDirectory(srcPath)) {
                        Files.createDirectories(destPath);
                    } else {
                        Files.copy(srcPath, destPath);
                    }
                } catch (IOException e) {
                    // Wrap checked IOException because Stream.forEach cannot throw IOException directly
                    throw new RuntimeException("Failed copying template file: " + srcPath, e);
                }
            });
        } catch (RuntimeException e) {
            // Unwrap the underlying IOException so callers see a clean IOException
            if (e.getCause() instanceof IOException ioEx) {
                throw ioEx;
            }
            throw e;
        }
    }

    //builds the base docker command to use in each new command
    private List<String> buildDockerRunPrefix(Path absProjectDir) {
        // Mutable list because callers append step-specific subcommands after the image name
        List<String> cmd = new ArrayList<>();
        cmd.add("docker"); // Invoke the Docker CLI binary
        cmd.add("run"); // Create and start a new container from an image
        cmd.add("--rm"); // Automatically delete the container when its main process exits
        // Gets the "uid:gid" of the project owner on the host
        // This lets Maven/OpenCode write files such as target/ even when the host
        String owner = projectOwner(absProjectDir);
        if (owner != null) {
            cmd.add("--user");// Docker flag to set the container process UID:GID
            cmd.add(owner);
        }
        cmd.add("-e");
        cmd.add("HOME=/home/harnessuser");// Provide a valid HOME when the UID isn't in /etc/passwd
        cmd.add("-v"); // Mount a host path into the container filesystem
        cmd.add(absProjectDir + ":" + CONTAINER_WORKDIR); // Bind-mount host project folder to /projeto
        cmd.add("-w"); // Set the working directory inside the container
        cmd.add(CONTAINER_WORKDIR); // Start commands inside /projeto
        cmd.add(imageName); // Specify the target Docker image (everything after this runs inside the container)
        return cmd;
    }

    // Returns the UID:GID that owns the generated project files.
    // Docker uses this value with --user so the container can write to the
    // bind-mounted /projeto directory.
    private String projectOwner(Path absProjectDir) {
        // Prefer pom.xml as the reference marker if present; otherwise fall back to the project folder
        Path marker = absProjectDir.resolve("pom.xml");
        if (!Files.exists(marker)) {
            // Fall back to the project directory itself.
            marker = absProjectDir;
        }
        try {
            // Read POSIX UID and GID from the host file/directory
            Number uid = (Number) Files.getAttribute(marker, "unix:uid");
            Number gid = (Number) Files.getAttribute(marker, "unix:gid");
            if (uid != null && gid != null) {
                return uid.longValue() + ":" + gid.longValue();
            }
        } catch (IOException | UnsupportedOperationException | IllegalArgumentException e) {
            // If ownership cannot be read, let Docker use the image's default user.
        }
        return null;
    }
    // Runs OpenCode inside a container with the user's prompt
    private CommandResult runAgent(Path absProjectDir, String prompt) throws IOException {
        List<String> cmd = buildDockerRunPrefix(absProjectDir);
        cmd.add("opencode");
        cmd.add("run");
        cmd.add(prompt);
        return runner.runCommand(new CommandSpec(cmd));
    }

    // Runs `mvn -B verify` inside a container to build and verify the project
    private CommandResult runVerify(Path absProjectDir) throws IOException {
        List<String> cmd = buildDockerRunPrefix(absProjectDir);
        cmd.add("mvn");
        cmd.add("-B"); // Run Maven in batch mode for clean CI/harness logs
        cmd.add("-Dmaven.repo.local=/home/harnessuser/.m2/repository");// Explicitly point Maven's local repository to a fixed path inside the container
        cmd.add("verify");
        
        return runner.runCommand(new CommandSpec(cmd));
    }

    // Immutable outcome object: overall success, failed/final stage label, and last CommandResult
    public record HarnessPipelineResult(boolean success, String failedStep, CommandResult lastResult) {
    }
}