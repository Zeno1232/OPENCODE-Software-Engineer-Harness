package harness;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class CommandRunnerTest {
    
private final CommandRunner cr = new CommandRunner();

@Test 
void runsValidCommandAndOutput(){
    CommandResult result = cr.runCommand(new CommandSpec(List.of("java", "-version")));

    assertEquals(0, result.exitCode());
    assertTrue(result.output().contains("openjdk"));
}

@Test 
void returnMinus1WhenNoCommand(){
    CommandResult result = cr.runCommand(new CommandSpec(List.of("randomBS")));

    assertEquals(-1, result.exitCode());
    assertTrue(result.output().startsWith("Could not run command"));

}
}
