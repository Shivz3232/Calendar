package calendar.controller.textual.parser;

import calendar.controller.textual.Command;
import calendar.controller.textual.commands.CreateCalendarCommand;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This class represents the parser for create calendar command.
 */
public class CreateCalendarCommandParser extends AbstractParser {
  private final Pattern pattern =
      Pattern.compile("--name (?<name>.*) --timezone (?<area>\\w+)/(?<location>\\w+)");

  @Override
  public Command parse(Scanner scanner) {
    String input = scanner.nextLine();

    Matcher matcher = pattern.matcher(input);
    if (!matcher.find()) {
      return null;
    }

    return new CreateCalendarCommand(matcher.group("name"), matcher.group("area"),
        matcher.group("location"));
  }
}
