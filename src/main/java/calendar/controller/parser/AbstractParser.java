package calendar.controller.parser;

import calendar.controller.ICommand;
import calendar.controller.IParser;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public abstract class AbstractParser implements IParser {
  protected final DateTimeFormatter dateFormat =  DateTimeFormatter.ofPattern("yyyy-MM-dd");
  protected final DateTimeFormatter dateTimeFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

  @Override
  public abstract ICommand parse(Scanner scanner);
}
