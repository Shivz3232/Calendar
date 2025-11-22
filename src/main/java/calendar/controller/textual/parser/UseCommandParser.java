package calendar.controller.textual.parser;

import calendar.controller.textual.Command;
import calendar.controller.textual.commands.UseCalendarCommand;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This class represents the parser for the use command.
 */
public class UseCommandParser extends AbstractParser {
  private final Pattern pattern = Pattern.compile("calendar --name (?<name>.+)");

  @Override
  public Command parse(Scanner scanner) {
    Matcher matcher = pattern.matcher(scanner.nextLine());

    if (!matcher.find()) {
      return null;
    }

    return new UseCalendarCommand(matcher.group("name"));
  }
}
