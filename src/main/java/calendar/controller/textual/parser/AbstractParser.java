package calendar.controller.textual.parser;

import calendar.controller.textual.Command;
import calendar.controller.textual.Parser;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

/**
 * An abstract parser class implementing the Parser interface.
 */
public abstract class AbstractParser implements Parser {
  protected final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd");
  protected final DateTimeFormatter dateTimeFormat =
      DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

  @Override
  public abstract Command parse(Scanner scanner);
}
