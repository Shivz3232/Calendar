package calendar.controller;

import calendar.controller.parser.CreateCommandParser;
import calendar.controller.parser.ExportCommandParser;
import calendar.controller.parser.EditCommandParser;
import calendar.controller.parser.PrintCommandParser;
import calendar.model.IModel;
import calendar.view.IView;
import java.util.HashMap;
import java.util.Objects;
import java.util.Scanner;

public class Controller implements IController {
  private final Readable reader;
  private final HashMap<String, IParser> parsers;

  public Controller(Readable reader) {
    this.reader = Objects.requireNonNull(reader);

    this.parsers = new HashMap<>();
    parsers.put("create", new CreateCommandParser());
    parsers.put("print", new PrintCommandParser());
    parsers.put("export", new ExportCommandParser());
    parsers.put("edit", new EditCommandParser());
  }

  public void go(IModel model, IView view) {
    Objects.requireNonNull(model);

    Scanner scanner = new Scanner(this.reader);
    while (true) {
      String input = scanner.next();

      if (input.equals("exit")) {
        break;
      }

      IParser parser = parsers.get(input);
      if (parser == null) {
        view.render("Unknown command" + System.lineSeparator());
        scanner.nextLine();
        continue;
      }

      ICommand command = parser.parse(scanner);
      if (command == null) {
        view.render("Unknown command" + System.lineSeparator());
        scanner.nextLine();
        continue;
      }

      try {
        command.execute(model, view);
      } catch (IllegalArgumentException e) {
        view.render(e.getMessage() + System.lineSeparator());
      }
    }
  }
}
