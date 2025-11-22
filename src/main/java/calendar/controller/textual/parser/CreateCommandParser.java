package calendar.controller.textual.parser;

import calendar.controller.textual.Command;
import calendar.controller.textual.Parser;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * This class is responsible to parse the various create commands using regular expressions.
 */
public class CreateCommandParser extends AbstractParser {
  private final Map<String, Parser> subParsers;

  /**
   * Constructor for Create Command Parser.
   */
  public CreateCommandParser() {
    super();

    subParsers = new HashMap<>();
    subParsers.put("event", new CreateEventCommandParser());
    subParsers.put("calendar", new CreateCalendarCommandParser());
  }

  @Override
  public Command parse(Scanner scanner) {
    if (!scanner.hasNext()) {
      return null;
    }

    String entity = scanner.next();

    Parser subParser = subParsers.get(entity);
    if (subParser == null) {
      return null;
    }

    return subParser.parse(scanner);
  }
}
