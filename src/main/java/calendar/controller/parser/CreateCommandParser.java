package calendar.controller.parser;

import calendar.controller.ICommand;
import calendar.controller.IParser;
import calendar.controller.commands.CreateCommand;
import calendar.model.event.Event;
import calendar.model.event.Weekday;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CreateCommandParser implements IParser {
  private final DateTimeFormatter dateFormat =  DateTimeFormatter.ofPattern("yyyy-MM-dd");
  private final DateTimeFormatter dateTimeFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

  private final Pattern basePattern = Pattern.compile(
      "event (?<subject>.*) from (?<from>\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) to (?<to>\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2})");
  private final Pattern repetitionPattern = Pattern.compile(
      "event (?<subject>.*) from (?<from>\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) to (?<to>\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) repeats (?<weekdays>[UMTWRFS]{1,7}) for (?<repetition>\\d)+ times");
  private final Pattern repeatUntilPattern = Pattern.compile(
      "event (?<subject>.*) from (?<from>\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) to (?<to>\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}) repeats (?<weekdays>[UMTWRFS]{1,7}) until (?<repeatUntil>\\d{4}-\\d{2}-\\d{2})");
  private final Pattern baseAllDayPattern =
      Pattern.compile("event (?<subject>.*) on (?<on>\\d{4}-\\d{2}-\\d{2})");
  private final Pattern allDayRepetitionPattern = Pattern.compile(
      "event (?<subject>.*) on (?<on>\\d{4}-\\d{2}-\\d{2}) repeats (?<weekdays>[UMTWRFS]{1,7}) for (?<repetition>\\d+) times");
  private final Pattern allDayRepeatUntilPattern = Pattern.compile(
      "event (?<subject>.*) on (?<on>\\d{4}-\\d{2}-\\d{2}) repeats (?<weekdays>[UMTWRFS]{1,7}) until (?<repeatUntil>\\d{4}-\\d{2}-\\d{2})");

  public CreateCommandParser() {}

  @Override
  public ICommand parse(Scanner scanner) {
    String input = scanner.nextLine();
    Matcher matcher;
    if ((matcher = allDayRepeatUntilPattern.matcher(input)).find()) {
      return buildAllDayRepeatUntilCommand(matcher);
    } else if ((matcher = allDayRepetitionPattern.matcher(input)).find()) {
      return buildAllDayRepetitionCommand(matcher);
    } else if ((matcher = baseAllDayPattern.matcher(input)).find()) {
      return buildBaseAllDayCommand(matcher);
    } else if ((matcher = repeatUntilPattern.matcher(input)).find()) {
      return buildRepeatUntilCommand(matcher);
    } else if ((matcher = repetitionPattern.matcher(input)).find()) {
      return buildRepetitionCommand(matcher);
    } else if ((matcher = basePattern.matcher(input)).find()) {
      return buildBaseCommand(matcher);
    }

    return null;
  }

  private ICommand buildAllDayRepeatUntilCommand(Matcher matcher) {
    Event.EventBuilder builder = getEventBuilder();

    builder.subject(matcher.group("subject"));

    LocalDateTime date = LocalDateTime.parse(matcher.group("on"), dateFormat);
    builder.startsAt(date.withHour(8));
    builder.endsAt(date.withHour(17));

    builder.weekdays(buildWeekdaysArr(matcher.group("weekdays")));
    builder.repeatUntil(LocalDateTime.parse(matcher.group("repeatUntil"), dateFormat));

    return new CreateCommand(builder.build());
  }

  private ICommand buildAllDayRepetitionCommand(Matcher matcher) {
    Event.EventBuilder builder = getEventBuilder();

    builder.subject(matcher.group("subject"));

    LocalDateTime date = LocalDateTime.parse(matcher.group("on"), dateFormat);
    builder.startsAt(date.withHour(8));
    builder.endsAt(date.withHour(17));

    builder.weekdays(buildWeekdaysArr(matcher.group("weekdays")));
    builder.repetition(Integer.parseInt(matcher.group("repetition")));

    return new CreateCommand(builder.build());
  }

  private ICommand buildBaseAllDayCommand(Matcher matcher) {
    Event.EventBuilder builder = getEventBuilder();

    builder.subject(matcher.group("subject"));

    LocalDateTime date = LocalDateTime.parse(matcher.group("on"), dateFormat);

    builder.startsAt(date.withHour(8));
    builder.endsAt(date.withHour(17));

    return new CreateCommand(builder.build());
  }

  private ICommand buildRepeatUntilCommand(Matcher matcher) {
    Event.EventBuilder builder = getEventBuilder();

    builder.subject(matcher.group("subject"));
    builder.startsAt(LocalDateTime.parse(matcher.group("from"), dateTimeFormat));
    builder.endsAt(LocalDateTime.parse(matcher.group("to"), dateTimeFormat));
    builder.weekdays(buildWeekdaysArr(matcher.group("weekdays")));
    builder.repeatUntil(LocalDateTime.parse(matcher.group("repeatUntil"), dateTimeFormat));

    return new CreateCommand(builder.build());
  }

  private ICommand buildRepetitionCommand(Matcher matcher) {
    Event.EventBuilder builder = getEventBuilder();

    builder.subject(matcher.group("subject"));
    builder.startsAt(LocalDateTime.parse(matcher.group("from"), dateTimeFormat));
    builder.endsAt(LocalDateTime.parse(matcher.group("to"), dateTimeFormat));
    builder.weekdays(buildWeekdaysArr(matcher.group("weekdays")));
    builder.repeatUntil(LocalDateTime.parse(matcher.group("repetition")));

    return new CreateCommand(builder.build());
  }

  private ICommand buildBaseCommand(Matcher matcher) {
    Event.EventBuilder builder = getEventBuilder();

    builder.subject(matcher.group("subject"));
    builder.startsAt(LocalDateTime.parse(matcher.group("from"), dateTimeFormat));
    builder.endsAt(LocalDateTime.parse(matcher.group("to"), dateTimeFormat));

    return new CreateCommand(builder.build());
  }

  private Event.EventBuilder getEventBuilder() {
    return new Event.EventBuilder();
  }

  private HashSet<Weekday> buildWeekdaysArr(String weekdaysStr) {
    HashSet<Weekday> weekdays = new HashSet<>();
    for (char c : weekdaysStr.toCharArray()) {
      Weekday weekday = Weekday.fromChar(c);

      if (weekdays.contains(weekday)) {
        throw new IllegalArgumentException("Weekdays cannot be repeated");
      } else {
        weekdays.add(weekday);
      }
    }

    return weekdays;
  }
}
