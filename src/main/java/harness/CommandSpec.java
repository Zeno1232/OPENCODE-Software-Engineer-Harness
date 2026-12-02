package harness;
import java.util.List;

public record CommandSpec (List<String> command){

    public CommandSpec{

        if (command == null){
            throw new IllegalArgumentException("command cant be null");
        }
        if (command.isEmpty()){
            throw new IllegalArgumentException("command cant be empty or null");
        }
    }
}