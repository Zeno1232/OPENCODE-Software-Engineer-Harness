package harness;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
/**
 * CommandRunner runs one command and returns it's exit code and output
 */
public class CommandRunner {
    /**
     * runs the command and returns the exit code and output(this includes stdout and stderr)
     * @param spec the command to be run (program + arguments)
     * @return exit code and output
     */
    public CommandResult runCommand (CommandSpec spec){
        //creates a new process builder with the command of the input spec
        ProcessBuilder pb = new ProcessBuilder(spec.command());
        //merges standard error and standard output
        pb.redirectErrorStream(true);

        try {
            //starts the command
            Process process = pb.start();
            //closes the input for the process so it dosnt have to  wait, since no input will be sent
            process.getOutputStream().close();
            
            String output;
            try(InputStream is = process.getInputStream()){//gets the output from the process
                //creates an array of bytes to storee the output
                byte[] rawBytesIs = is.readAllBytes();
                //decodes bytes to a string of utf8
                output = new String(rawBytesIs, StandardCharsets.UTF_8);
            }

            //waits for the process to terminate and gives the exit code
            int exitcode = process.waitFor();
            return new CommandResult(exitcode, output);
        //Covers process launch failures and probleams with streams
        } catch (IOException e) {
            return new CommandResult(-1,"Could not run command " + e.getMessage());
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();// log the fact an interruption took place by setting the interrupted flag
            return new CommandResult(-1,"Command Interrupted " + e.getMessage());
        }

    }
}
