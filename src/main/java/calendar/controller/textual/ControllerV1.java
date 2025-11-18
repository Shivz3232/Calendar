package calendar.controller.textual;

import calendar.controller.Command;
import calendar.controller.Parser;
import calendar.controller.parser.CopyEventCommandParser;
import calendar.controller.parser.CreateCommandParser;
import calendar.controller.parser.EditCommandParser;
import calendar.controller.parser.ExportCommandParser;
import calendar.controller.parser.PrintCommandParser;
import calendar.controller.parser.ShowStatusCommandParser;
import calendar.controller.parser.UseCommandParser;
import calendar.model.Model;
import calendar.view.textual.View;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;

/**
 * This class represents the controller of the calendar application.
 */
public class ControllerV1 implements Controller {
  private final Model model;
  private final View view;
  private final Map<String, Parser> parsers;

  /**
   * Initialize the controller using a specific input source.
   *
   * @param model The model controller will use for the Model layer.
   * @param view  The view controller will use for the View layer.
   */
  public ControllerV1(Model model, View view) {
    this.model = Objects.requireNonNull(model);
    this.view = Objects.requireNonNull(view);

    this.parsers = new HashMap<>();
    parsers.put("create", new CreateCommandParser());
    parsers.put("print", new PrintCommandParser());
    parsers.put("export", new ExportCommandParser());
    parsers.put("edit", new EditCommandParser());
    parsers.put("show", new ShowStatusCommandParser());
    parsers.put("use", new UseCommandParser());
    parsers.put("copy", new CopyEventCommandParser());
  }

  /**
   * A method to start the controller.
   *
   * @param readable Source for the input.
   */
  public void go(Readable readable) {
    Scanner scanner = new Scanner(readable);
    while (true) {
      String input = scanner.next();

      if (input.equals("exit")) {
        break;
      }

      Parser parser = parsers.get(input);
      if (parser == null) {
        view.render("Unknown command").render(System.lineSeparator());
        scanner.nextLine();
        continue;
      }

      Command command = parser.parse(scanner);
      if (command == null) {
        view.render("Unknown command").render(System.lineSeparator());
        continue;
      }

      try {
        command.execute(model, view);
      } catch (IllegalArgumentException e) {
        view.render(e.getMessage()).render(System.lineSeparator());
      }
    }
  }
}
