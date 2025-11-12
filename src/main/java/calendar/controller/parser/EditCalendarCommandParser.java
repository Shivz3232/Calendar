package calendar.controller.parser;

import calendar.controller.Command;
import calendar.controller.commands.EditCalendarCommand;

import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EditCalendarCommandParser extends AbstractParser {
  // Parses only the flags (not "edit calendar")
  // Example inputs:
  //   --name Work --property name Work_2026
  //   --name Work --property timezone America/New_York
  private final Pattern pattern =
      Pattern.compile("--name\\s+(?<name>\\S+)\\s+--property\\s+(?<property>\\w+)\\s+(?<value>.+)");

  @Override
  public Command parse(Scanner scanner) {
    String input = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    Matcher matcher = pattern.matcher(input);

    if (!matcher.matches()) {
      throw new IllegalArgumentException(
          "Invalid command format. Expected: --name <name> --property <property> <new-value>");
    }

    String name = matcher.group("name");
    String property = matcher.group("property");
    String value = matcher.group("value");

    if (!property.equalsIgnoreCase("name") && !property.equalsIgnoreCase("timezone")) {
      throw new IllegalArgumentException(
          "Invalid property: " + property + ". Allowed: name, timezone.");
    }

    if (property.equalsIgnoreCase("timezone") && !value.matches("\\w+/\\w+")) {
      throw new IllegalArgumentException(
          "Invalid timezone format. Example: America/New_York");
    }

    return new EditCalendarCommand(name, property, value);
  }
}