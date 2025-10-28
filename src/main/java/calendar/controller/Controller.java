package calendar.controller;

import calendar.controller.parser.CreateCommandParser;
import calendar.controller.parser.ExportCommandParser;
import calendar.controller.parser.EditCommandParser;
import calendar.controller.parser.PrintCommandParser;
import calendar.model.IModel;
import calendar.view.IView;
import java.util.Objects;
import java.util.Scanner;

public class Controller implements IController {
  private final IParser createCommandParser = new CreateCommandParser();
  private final IParser printCommandParser = new PrintCommandParser();
  private final IParser exportCommandParser = new ExportCommandParser();
  private final IParser editCommandParser = new EditCommandParser();
  private final Readable reader;

  public Controller(Readable reader) {
    this.reader = Objects.requireNonNull(reader);
  }

  public void go(IModel model, IView view) {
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
            command = editCommandParser.parse(scanner);
            break;
          case "print":
            command = printCommandParser.parse(scanner);
            break;
          case "export":
            command = exportCommandParser.parse(scanner);
            break;
          case "show":
          default:
            command = null;
            break;
        }

        if (command == null) {
          view.render("Unknown command\n");
          scanner.nextLine();
          continue;
        }

        command.execute(model, view);
      } catch (IllegalArgumentException e) {
        view.render(e.getMessage());
        view.render("\n");
      }
    }
  }
}
