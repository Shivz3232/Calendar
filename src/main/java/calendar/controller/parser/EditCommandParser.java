package calendar.controller.parser;

import calendar.controller.Command;
import calendar.controller.Parser;
import calendar.controller.commands.EditCommand;
import calendar.controller.commands.EditProperty;
import calendar.controller.commands.EditScope;
import calendar.model.Event;
import calendar.model.EventV1;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EditCommandParser implements Parser {
  private final DateTimeFormatter dateTimeFormat =
      DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

  private final Pattern editEventPattern = Pattern.compile(
      "event (?<property>\\w+) (?<subject>.*) from (?<from>\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) to (?<to>\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) with (?<newValue>.+)");

  private final Pattern editEventsPattern = Pattern.compile(
      "events (?<property>\\w+) (?<subject>.*) from (?<from>\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) with (?<newValue>.+)");

  private final Pattern editSeriesPattern = Pattern.compile(
      "series (?<property>\\w+) (?<subject>.*) from (?<from>\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) with (?<newValue>.+)");

  public EditCommandParser() {
  }

  @Override
  public Command parse(Scanner scanner) {
    String input = scanner.nextLine();
    Matcher matcher;

    if ((matcher = editSeriesPattern.matcher(input)).find()) {
      return buildEditCommandWithoutEndTime(matcher, EditScope.SERIES);
    } else if ((matcher = editEventsPattern.matcher(input)).find()) {
      return buildEditCommandWithoutEndTime(matcher, EditScope.FORWARD);
    } else if ((matcher = editEventPattern.matcher(input)).find()) {
      return buildEditCommandWithEndTime(matcher, EditScope.SINGLE);
    }

    return null;
  }

  private Command buildEditCommandWithEndTime(Matcher matcher, EditScope scope) {
    EditProperty property = parseProperty(matcher.group("property"));
    String subject = matcher.group("subject");
    LocalDateTime startsAt = LocalDateTime.parse(matcher.group("from"), dateTimeFormat);
    LocalDateTime endsAt = LocalDateTime.parse(matcher.group("to"), dateTimeFormat);
    String newValue = matcher.group("newValue");

    EventV1.Builder builder = new EventV1.Builder();
    builder.subject(subject);
    builder.startsAt(startsAt);
    builder.endsAt(endsAt);
    Event targetEvent = builder.build();

    return new EditCommand(scope, property, targetEvent, newValue);
  }

  private Command buildEditCommandWithoutEndTime(Matcher matcher, EditScope scope) {
    EditProperty property = parseProperty(matcher.group("property"));
    String subject = matcher.group("subject");
    LocalDateTime startsAt = LocalDateTime.parse(matcher.group("from"), dateTimeFormat);
    String newValue = matcher.group("newValue");

    EventV1.Builder builder = new EventV1.Builder();
    builder.subject(subject);
    builder.startsAt(startsAt);
    builder.endsAt(startsAt.plusHours(1));
    Event targetEvent = builder.build();

    return new EditCommand(scope, property, targetEvent, newValue);
  }

  private EditProperty parseProperty(String propertyStr) {
    switch (propertyStr.toLowerCase()) {
      case "subject":
        return EditProperty.SUBJECT;
      case "start":
        return EditProperty.START;
      case "end":
        return EditProperty.END;
      case "description":
        return EditProperty.DESCRIPTION;
      case "location":
        return EditProperty.LOCATION;
      case "status":
        return EditProperty.STATUS;
      default:
        throw new IllegalArgumentException("Invalid property: " + propertyStr);
    }
  }
}