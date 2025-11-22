package calendar.controller.textual.parser;

import calendar.controller.textual.Command;
import calendar.controller.textual.commands.CopyEventCommand;
import calendar.controller.textual.commands.CopyEventsInRangeCommand;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This class represents the parser for copy event command.
 */
public class CopyEventCommandParser extends AbstractParser {
  private final Pattern singleEventPattern = Pattern.compile(
      "event (?<subject>.+) on (?<on>\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2})"
          + " --target (?<calendar>.+) to (?<to>\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2})");
  private final Pattern eventsOnDatePattern = Pattern.compile("events"
      + " on (?<on>\\d{4}-\\d{2}-\\d{2}) --target (?<calendar>.+) to (?<to>\\d{4}-\\d{2}-\\d{2})");
  private final Pattern eventsInRangePattern = Pattern.compile("events between"
      + " (?<start>\\d{4}-\\d{2}-\\d{2}) and (?<end>\\d{4}-\\d{2}-\\d{2})"
      + " --target (?<calendar>.+) to (?<to>\\d{4}-\\d{2}-\\d{2})");

  @Override
  public Command parse(Scanner scanner) {
    String input = scanner.nextLine();

    Matcher matcher;
    if ((matcher = singleEventPattern.matcher(input)).find()) {
      return buildCopySingleEventCommand(matcher);
    } else if ((matcher = eventsOnDatePattern.matcher(input)).find()) {
      return buildCopyEventsOnDateCommand(matcher);
    } else if ((matcher = eventsInRangePattern.matcher(input)).find()) {
      return buildCopyEventsInRangeCommand(matcher);
    }

    return null;
  }

  private Command buildCopySingleEventCommand(Matcher matcher) {
    return new CopyEventCommand(
        matcher.group("subject"),
        LocalDateTime.parse(matcher.group("on"), dateTimeFormat),
        matcher.group("calendar"),
        LocalDateTime.parse(matcher.group("to"), dateTimeFormat)
    );
  }

  private Command buildCopyEventsOnDateCommand(Matcher matcher) {
    LocalDate on = LocalDate.parse(matcher.group("on"), dateFormat);

    return new CopyEventsInRangeCommand(
        on.atStartOfDay(),
        on.plusDays(1).atStartOfDay(),
        matcher.group("calendar"),
        LocalDate.parse(matcher.group("to"), dateFormat)
    );
  }

  private Command buildCopyEventsInRangeCommand(Matcher matcher) {
    return new CopyEventsInRangeCommand(
        LocalDate.parse(matcher.group("start"), dateFormat).atStartOfDay(),
        LocalDate.parse(matcher.group("end"), dateFormat).plusDays(1).atStartOfDay(),
        matcher.group("calendar"),
        LocalDate.parse(matcher.group("to"), dateFormat)
    );
  }
}
