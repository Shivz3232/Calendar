package calendar.controller.textual.parser;

import calendar.controller.textual.Command;
import calendar.controller.textual.Parser;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * This class is responsible to parse the various edit commands using regular expressions.
 */
public class EditCommandParser extends AbstractParser {
  private final Map<String, Parser> subParsers;

  /**
   * Constructor for the edit command parser.
   */
  public EditCommandParser() {
    super();

    subParsers = new HashMap<>();
    subParsers.put("event", new EditEventCommandParser());
    subParsers.put("calendar", new EditCalendarCommandParser());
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
