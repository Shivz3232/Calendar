package calendar.controller.textual.parser;

import calendar.controller.textual.Command;
import calendar.controller.textual.commands.CsvExportCommand;
import calendar.controller.textual.commands.IcalExportCommand;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This class is responsible to parse the export command input using regular expression.
 */
public class ExportCommandParser extends AbstractParser {
  private final Pattern csvPattern = Pattern.compile("cal (?<filepath>.+.csv)");
  private final Pattern icalPattern = Pattern.compile("cal (?<filepath>.+.ics)");

  @Override
  public Command parse(Scanner scanner) {
    String input = scanner.nextLine();

    Matcher matcher;
    if ((matcher = csvPattern.matcher(input)).find()) {
      return new CsvExportCommand(matcher.group("filepath"));
    } else if ((matcher = icalPattern.matcher(input)).find()) {
      return new IcalExportCommand(matcher.group("filepath"));
    }

    return null;
  }
}
