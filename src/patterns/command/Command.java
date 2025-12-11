// Location: src/patterns/command/Command.java

package patterns.command;

public interface Command {
    void execute();
    void undo();
    String getDescription();
}