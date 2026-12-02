package harness;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;


class CommandSpecTest {
    
    @Test
    void storeComandArg(){

        List <String> command = List.of("java","-version");
        CommandSpec spec = new CommandSpec(command);
        
        assertEquals(command, spec.command());
    }

    @Test
    void throwWhenCommandNull(){
        
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new CommandSpec(null));
        assertEquals("command cant be null", ex.getMessage());
    }

    @Test
    void throwWhenCommandIsEmpty(){
        
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new CommandSpec(List.of()));
        assertEquals("command cant be empty", ex.getMessage());
    }
}
