package harness;
import java.util.List;
//records the list of strings that make up a command
public record CommandSpec (List<String> command){
//Reject null and empty commands and throws exceptions
    public CommandSpec{

        if (command == null){
            throw new IllegalArgumentException("command cant be null");
        }
        if (command.isEmpty()){
            throw new IllegalArgumentException("command cant be emmpty");
        }
    }
}