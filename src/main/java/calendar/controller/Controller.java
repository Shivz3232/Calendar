package calendar.controller;

import calendar.controller.parser.CreateCommandParser;
import calendar.model.IModel;
import java.io.IOException;
import java.util.Objects;
import java.util.Scanner;

public class Controller implements IController{
  private final IParser createCommandParser = new CreateCommandParser();
  private final Readable reader;
  private final Appendable writer;

  public Controller(Readable reader, Appendable writer) {
    this.reader = Objects.requireNonNull(reader);
    this.writer = Objects.requireNonNull(writer);
  }

  public void go(IModel model) throws IOException {
    Objects.requireNonNull(model);

    Scanner scanner = new Scanner(this.reader);
    while (true) {
      String input = scanner.next();

      ICommand command;
      try {
        switch (input) {
          case "exit":
            return;
          case "create":
            command = createCommandParser.parse(scanner);
            break;
          case "edit":
          case "print":
          case "export":
          case "show":
          default:
            command = null;
            break;
        }
      } catch (IllegalArgumentException e) {
        writer.append(e.getMessage());
        continue;
      }

      if (command == null) {
        writer.append("Unknown command\n");
        continue;
      }

      command.execute(model);
    }
  }
}
