package calendar.controller.parser;

import calendar.controller.ICommand;
import calendar.controller.IParser;
import calendar.controller.commands.EditCommand;
import calendar.controller.commands.EditScope;
import calendar.controller.commands.EditProperty;
import calendar.model.event.Event;
import calendar.model.IEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EditCommandParser implements IParser {
  private final DateTimeFormatter dateTimeFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

  private final Pattern editEventPattern = Pattern.compile(
      "event (?<property>\\w+) (?<subject>.*) from (?<from>\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) to (?<to>\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) with (?<newValue>.+)");

  private final Pattern editEventsPattern = Pattern.compile(
      "events (?<property>\\w+) (?<subject>.*) from (?<from>\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) with (?<newValue>.+)");

  private final Pattern editSeriesPattern = Pattern.compile(
      "series (?<property>\\w+) (?<subject>.*) from (?<from>\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) with (?<newValue>.+)");

  public EditCommandParser() {}

  @Override
  public ICommand parse(Scanner scanner) {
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

  private ICommand buildEditCommandWithEndTime(Matcher matcher, EditScope scope) {
    EditProperty property = parseProperty(matcher.group("property"));
    String subject = matcher.group("subject");
    LocalDateTime startsAt = LocalDateTime.parse(matcher.group("from"), dateTimeFormat);
    LocalDateTime endsAt = LocalDateTime.parse(matcher.group("to"), dateTimeFormat);
    String newValue = matcher.group("newValue");

    Event.EventBuilder builder = new Event.EventBuilder();
    builder.subject(subject);
    builder.startsAt(startsAt);
    builder.endsAt(endsAt);
    IEvent targetEvent = builder.build();

    return new EditCommand(scope, property, targetEvent, newValue);
  }

  private ICommand buildEditCommandWithoutEndTime(Matcher matcher, EditScope scope) {
    EditProperty property = parseProperty(matcher.group("property"));
    String subject = matcher.group("subject");
    LocalDateTime startsAt = LocalDateTime.parse(matcher.group("from"), dateTimeFormat);
    String newValue = matcher.group("newValue");

    Event.EventBuilder builder = new Event.EventBuilder();
    builder.subject(subject);
    builder.startsAt(startsAt);
    builder.endsAt(startsAt.plusHours(1));
    IEvent targetEvent = builder.build();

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