package calendar.controller.parser;

import calendar.controller.ICommand;
import calendar.controller.commands.PrintCommand;
import java.io.Writer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PrintCommandParser extends AbstractParser {
  private final Appendable writer;
  private final Pattern singleDayPattern = Pattern.compile("events on (?<on>\\d{4}-\\d{2}-\\d{2})");
  private final Pattern rangePattern = Pattern.compile("events from (?<from>\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) to (?<to>\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2})");

  public PrintCommandParser(Appendable writer) {
    this.writer = Objects.requireNonNull(writer);
  }

  @Override
  public ICommand parse(Scanner scanner) {
    String input = scanner.nextLine();

    Matcher matcher;
    LocalDateTime from;
    LocalDateTime to;
    if ((matcher = singleDayPattern.matcher(input)).find()) {
      from = LocalDate.parse(matcher.group("on"), dateFormat).atStartOfDay();
      to = from.plusDays(1);

      return new PrintCommand(from, to, writer);
    } else if ((matcher = rangePattern.matcher(input)).find()) {
      from = LocalDateTime.parse(matcher.group("from"), dateTimeFormat);
      to = LocalDateTime.parse(matcher.group("to"), dateTimeFormat);

      return new PrintCommand(from, to, writer);
    }

    return null;
  }
}
