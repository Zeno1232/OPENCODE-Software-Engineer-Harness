package harness;

import java.nio.file.Path;
import java.util.Scanner;

/**
 * se receber argumentos no terminal usa-os diretamente
 * se não receber abre um scanner e pede prompts
 */
public class Cli {

    public static void main(String[] args) {
        String prompt = null;
        Path targetProjectPath = null;

        if (args.length >= 2) {
            prompt = args[0];
            targetProjectPath = Path.of(args[1]);
        } else {
            System.out.println("=== OpenCode Harness ===");
            
            // o uso de try garante que o scanner fecha sozinho e liberta o terminal
            try (Scanner scanner = new Scanner(System.in)) {
                
                System.out.print("> What would you like to do? ");
                prompt = scanner.nextLine();

                System.out.print("> Where do you want it? (give a path!) ");
                String pathInput = scanner.nextLine();
                if (!pathInput.isBlank()) {
                    targetProjectPath = Path.of(pathInput);
                }

            } catch (Exception e) {
                System.err.println("Error " + e.getMessage());
                System.exit(1);
            }
        }

        // verificar que não há valores null
        if (prompt == null || prompt.isBlank() || targetProjectPath == null) {
            System.err.println("Error: the prompt and the path can't be empty");
            System.err.println("You can also do: java -jar opencode-harness.jar \"<prompt>\" <path>");
            System.exit(1);
        }

        System.out.println("\n[Starting...]");
        System.out.println("Prompt: " + prompt);
        System.out.println("Project: " + targetProjectPath.toAbsolutePath());

        // Executa o pipeline ligando ao CommandRunner concreto e ao diretório de template
        try {
            // Instancia o CommandRunner (baseado em ProcessBuilder) e aponta para a pasta de template
            CommandRunner runner = new CommandRunner();
            Path templateDir = Path.of("templates/project");
            HarnessPipeline pipeline = new HarnessPipeline(runner, templateDir);

            // HarnessPipeline.run espera (projectDir, prompt)
            HarnessPipeline.HarnessPipelineResult result = pipeline.run(targetProjectPath, prompt);

            // Verifica se o OpenCode ou o Maven falharam e imprime a saída combinada
            if (!result.success()) {
                System.err.println("Pipeline failed at step: " + result.failedStep());
                if (result.lastResult() != null && result.lastResult().output() != null && !result.lastResult().output().isBlank()) {
                    System.err.println(result.lastResult().output());
                }
                System.exit(1);
            }

            System.out.println("All done!");
            System.exit(0);

        } catch (Exception e) {
            System.err.println("Critical error: " + e.getMessage());
            System.exit(1);
        }
    }      
}