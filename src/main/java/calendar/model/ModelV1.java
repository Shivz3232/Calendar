package calendar.model;

import calendar.controller.textual.commands.EditProperty;
import calendar.controller.textual.commands.ShowStatus;
import calendar.model.exceptions.ClashWithAnExistingEvent;
import calendar.model.util.SeriesDatesGenerator;
import calendar.view.textual.View;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.TimeZone;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * This class implements the first version of a Calendar model.
 * This version of the model uses the in-memory repository to store the events.
 *
 * <p>This model allows for creating a single event or an event series.
 * It allows for editing an event.
 * It allows for filtering events.
 * It also allows for iterating over all events.
 */
public class ModelV1 implements Model {
  private final Calendars calendars;

  /**
   * Initializes the model with an empty in-memory repository.
   */
  public ModelV1() {
    calendars = new Calendars();
  }

  @Override
  public void createEvent(Consumer<EventBuilder> consumer) {
    EventBuilder builder = new EventV1.Builder();
    consumer.accept(builder);

    adjustBuilderTimezone(builder);

    Event event = builder.build();

    if (calendars.exists(event)) {
      throw new IllegalArgumentException("Event already exists");
    }

    calendars.insert(event);
  }

  @Override
  public void createEventSeries(Consumer<EventBuilder> consumer, HashSet<DayOfWeek> weekdays,
                                int repetition) {
    if (weekdays == null || weekdays.isEmpty()) {
      throw new IllegalArgumentException("Weekdays cannot be null or empty");
    }

    EventBuilder eventBuilder =
        new EventV1.Builder().weekdays(weekdays).seriesId(UUID.randomUUID());
    consumer.accept(eventBuilder);
    adjustBuilderTimezone(eventBuilder);
    Event baseEvent = eventBuilder.build();

    if (!baseEvent.startsAt().toLocalDate().isEqual(baseEvent.endsAt().toLocalDate())) {
      throw new IllegalArgumentException("Event in a series cannot span more than 24 hours");
    }

    List<List<ZonedDateTime>> seriesDates =
        SeriesDatesGenerator.generate(baseEvent.startsAt(), baseEvent.endsAt(), weekdays,
            repetition);

    List<Event> eventsToBeInserted;
    try {
      eventsToBeInserted = generateEventsWithSeriesDates(eventBuilder, seriesDates);
    } catch (ClashWithAnExistingEvent e) {
      throw new IllegalArgumentException(e.getMessage());
    }

    calendars.insertAll(eventsToBeInserted);
  }

  @Override
  public void createEventSeries(Consumer<EventBuilder> consumer, HashSet<DayOfWeek> weekdays,
                                LocalDate repeatUntil) {
    if (weekdays == null || weekdays.isEmpty()) {
      throw new IllegalArgumentException("Weekdays cannot be null or empty");
    }

    if (repeatUntil == null) {
      throw new IllegalArgumentException("RepeatUntil cannot be null");
    }

    EventBuilder eventBuilder =
        new EventV1.Builder().weekdays(weekdays).seriesId(UUID.randomUUID());
    consumer.accept(eventBuilder);
    adjustBuilderTimezone(eventBuilder);
    Event baseEvent = eventBuilder.build();

    if (!baseEvent.startsAt().toLocalDate().isEqual(baseEvent.endsAt().toLocalDate())) {
      throw new IllegalArgumentException("Event in a series cannot span more than 24 hours");
    }

    if (repeatUntil.isBefore(baseEvent.endsAt().toLocalDate())) {
      throw new IllegalArgumentException("RepeatUntil has to be after endsAt");
    }

    List<List<ZonedDateTime>> seriesDates =
        SeriesDatesGenerator.generate(baseEvent.startsAt(), baseEvent.endsAt(), weekdays,
            repeatUntil);

    List<Event> eventsToBeInserted;
    try {
      eventsToBeInserted = generateEventsWithSeriesDates(eventBuilder, seriesDates);
    } catch (ClashWithAnExistingEvent e) {
      throw new IllegalArgumentException(e.getMessage());
    }

    calendars.insertAll(eventsToBeInserted);
  }

  @Override
  public List<Event> filterEvents(Predicate<Event> predicate) {
    return calendars.filter(predicate);
  }

  @Override
  public Iterable<Event> allEvents() {
    return calendars;
  }

  @Override
  public void editEvent(Event targetEvent, Event updatedEvent) {
    if (!calendars.exists(targetEvent)) {
      throw new IllegalArgumentException("Event not found");
    }

    calendars.delete(targetEvent);

    try {
      UUID newSeriesId =
          (targetEvent.startsAt().isEqual(updatedEvent.startsAt())) ? targetEvent.seriesId()
              : UUID.randomUUID();

      Event modifiedEvent = new EventV1.Builder(updatedEvent)
          .seriesId(newSeriesId)
          .build();

      if (calendars.exists(modifiedEvent)) {
        throw new IllegalArgumentException(
            "Event with same subject, start, and end already exists");
      }

      calendars.insert(modifiedEvent);
    } catch (IllegalArgumentException e) {
      calendars.insert(targetEvent);
      throw e;
    }
  }

  @Override
  public void editEvent(EditProperty property, Event targetEvent, String newValue) {
    EventBuilder builder = new EventV1.Builder(targetEvent);
    adjustBuilderTimezone(builder);
    targetEvent = builder.build();

    Event foundEvent = findEvent(targetEvent.subject(), targetEvent.startsAt(),
        targetEvent.endsAt());

    if (foundEvent == null) {
      throw new IllegalArgumentException("Event not found");
    }

    calendars.delete(foundEvent);

    UUID newSeriesId = (property == EditProperty.START) ? UUID.randomUUID()
        : foundEvent.seriesId();
    Event modifiedEvent = applyPropertyChangeWithSeriesId(foundEvent, property, newValue,
        newSeriesId);

    if (calendars.exists(modifiedEvent)) {
      throw new IllegalArgumentException(
          "Event with same subject, start, and end already exists");
    }

    calendars.insert(modifiedEvent);
  }

  @Override
  public void editEventsForward(Event targetEvent, Event updatedEvent) {
    if (!calendars.exists(targetEvent)) {
      throw new IllegalArgumentException("Event not found");
    }

    if (!updatedEvent.startsAt().toLocalDate().isEqual(targetEvent.endsAt().toLocalDate())) {
      throw new IllegalArgumentException("Event in a series cannot span across multiple days");
    }

    List<Event> eventsFromTarget =
        filterEvents(event -> event.seriesId().equals(targetEvent.seriesId()) &&
            (event.startsAt().isEqual(targetEvent.startsAt()) ||
                event.startsAt().isAfter(targetEvent.startsAt())));

    List<Event> modifiedEvents = new ArrayList<>();
    eventsFromTarget.forEach(calendars::delete);
    try {
      for (Event event : eventsFromTarget) {
        Event modified = applyChanges(event, updatedEvent);

        if (calendars.exists(modified)) {
          throw new IllegalArgumentException(
              "Edit would create event with same subject, start, and end as existing event");
        }

        modifiedEvents.add(modified);
      }
    } catch (IllegalArgumentException e) {
      calendars.insertAll(eventsFromTarget);
      throw e;
    }

    calendars.insertAll(modifiedEvents);
  }

  @Override
  public void editEventsForward(EditProperty property, Event targetEvent, String newValue) {
    EventBuilder builder = new EventV1.Builder(targetEvent);
    adjustBuilderTimezone(builder);
    targetEvent = builder.build();

    Event foundEvent = findEventByStartTime(targetEvent.subject(), targetEvent.startsAt());

    if (foundEvent == null) {
      throw new IllegalArgumentException("Event not found");
    }

    UUID seriesId = foundEvent.seriesId();
    List<Event> seriesEvents = calendars.filter(event -> event.seriesId().equals(seriesId));

    List<Event> eventsFromTarget = new ArrayList<>();

    for (Event event : seriesEvents) {
      if (!event.startsAt().isBefore(targetEvent.startsAt())) {
        eventsFromTarget.add(event);
      }
    }

    for (Event event : eventsFromTarget) {
      calendars.delete(event);
    }

    UUID newSeriesId = (property == EditProperty.START) ? UUID.randomUUID() : seriesId;
    List<Event> modifiedEvents = new ArrayList<>();

    for (Event event : eventsFromTarget) {
      Event modified = applyPropertyChangeWithSeriesId(event, property, newValue, newSeriesId);

      if (calendars.exists(modified)) {
        throw new IllegalArgumentException(
            "Edit would create event with same subject, start, and end as existing event");
      }

      modifiedEvents.add(modified);
    }

    calendars.insertAll(modifiedEvents);
  }

  @Override
  public void editEventSeries(Event targetEvent, Event updatedEvent) {
    if (!calendars.exists(targetEvent)) {
      throw new IllegalArgumentException("Event not found");
    }

    if (!updatedEvent.startsAt().toLocalDate().isEqual(targetEvent.endsAt().toLocalDate())) {
      throw new IllegalArgumentException("Event in a series cannot span across multiple days");
    }

    List<Event> eventsFromTarget =
        filterEvents(event -> event.seriesId().equals(targetEvent.seriesId()));

    List<Event> modifiedEvents = new ArrayList<>();
    eventsFromTarget.forEach(calendars::delete);
    try {
      for (Event event : eventsFromTarget) {
        Event modified = applyChanges(event, updatedEvent);

        if (calendars.exists(modified)) {
          throw new IllegalArgumentException(
              "Event with same subject, start, and end as existing event");
        }

        modifiedEvents.add(modified);
      }
    } catch (IllegalArgumentException e) {
      calendars.insertAll(eventsFromTarget);
      throw e;
    }

    calendars.insertAll(modifiedEvents);
  }

  @Override
  public void editEventSeries(EditProperty property, Event targetEvent, String newValue) {
    EventBuilder builder = new EventV1.Builder(targetEvent);
    adjustBuilderTimezone(builder);
    targetEvent = builder.build();

    Event foundEvent = findEventByStartTime(targetEvent.subject(), targetEvent.startsAt());

    if (foundEvent == null) {
      throw new IllegalArgumentException("Event not found");
    }

    UUID seriesId = foundEvent.seriesId();
    List<Event> seriesEvents = calendars.filter(event -> event.seriesId().equals(seriesId));

    for (Event event : seriesEvents) {
      calendars.delete(event);
    }

    UUID newSeriesId = (property == EditProperty.START) ? UUID.randomUUID() : seriesId;
    List<Event> modifiedEvents = new ArrayList<>();

    for (Event event : seriesEvents) {
      Event modified = applyPropertyChangeWithSeriesId(event, property, newValue, newSeriesId);

      if (calendars.exists(modified)) {
        throw new IllegalArgumentException(
            "Edit would create event with same subject, start, and end as existing event");
      }

      modifiedEvents.add(modified);
    }

    calendars.insertAll(modifiedEvents);
  }

  @Override
  public void exportToCsv(String filePath) {
    StringBuilder builder = new StringBuilder();

    builder.append("Subject,Description,Start Date,Start Time,End Date,End Time")
        .append(System.lineSeparator());

    DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("hh:mm a");
    for (Event e : allEvents()) {
      builder.append(
              String.format("%s,%s,%s,%s,%s,%s", escape(e.subject()), escape(e.description()),
                  e.startsAt().format(dateFmt), e.startsAt().format(timeFmt),
                  e.endsAt().format(dateFmt), e.endsAt().format(timeFmt)))
          .append(System.lineSeparator());
    }

    writeToFile(filePath, builder.toString());
  }

  @Override
  public void exportToIcal(String filePath) {
    StringBuilder builder = new StringBuilder();

    builder.append("BEGIN:VCALENDAR").append(System.lineSeparator())
        .append("VERSION:2.0").append(System.lineSeparator())
        .append("PRODID: Test").append(System.lineSeparator());

    DateTimeFormatter timestampFmt = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
    for (Event e : allEvents()) {
      builder.append("BEGIN:VEVENT").append(System.lineSeparator())
          .append("SUMMARY:").append(escape(e.subject())).append(System.lineSeparator())
          .append("DTSTAMP:").append(e.startsAt().format(timestampFmt))
          .append(System.lineSeparator())
          .append("DTSTART:").append(e.startsAt().format(timestampFmt))
          .append(System.lineSeparator())
          .append("DTEND:").append(e.endsAt().format(timestampFmt)).append(System.lineSeparator())
          .append("END:VEVENT").append(System.lineSeparator());
    }

    builder.append("END:VCALENDAR").append(System.lineSeparator());

    writeToFile(filePath, builder.toString());
  }

  @Override
  public ShowStatus showStatus(LocalDateTime dateTime) {
    ZonedDateTime zonedDateTime =
        dateTime.atZone(calendars.activeCalendar().getTimeZone().toZoneId());

    for (Event event : calendars) {
      if (zonedDateTime.isEqual(event.startsAt()) || zonedDateTime.isAfter(event.startsAt())
          && zonedDateTime.isBefore(event.endsAt())) {
        return ShowStatus.BUSY;
      }
    }
    return ShowStatus.AVAILABLE;
  }

  @Override
  public void useCalendar(String calendarName) {
    calendars.setActiveCalendar(calendarName);
  }

  @Override
  public void createCalendar(String calendarName, TimeZone timeZone) {
    calendars.createCalendar(calendarName, timeZone);
  }

  @Override
  public List<String> getCalendars() {
    return calendars.getCalendars();
  }

  @Override
  public List<Event> eventsInRange(LocalDateTime start, LocalDateTime end) {
    ZoneId currentZoneId = calendars.activeCalendar().getTimeZone().toZoneId();

    return filterEvents(
        event -> (event.endsAt().equals(start.atZone(currentZoneId))
            || event.endsAt().isAfter(
            start.atZone(currentZoneId)
        ))
            && (event.startsAt().equals(end.atZone(currentZoneId))
            || event.startsAt().isBefore(
            end.atZone(currentZoneId))));
  }

  @Override
  public void renameCalendar(String oldName, String newName) {
    calendars.renameCalendar(oldName, newName);
  }

  @Override
  public void updateCalendarTimezone(String calendarName, TimeZone newTimeZone) {
    calendars.updateCalendarTimezone(calendarName, newTimeZone);
  }

  @Override
  public void copyEvent(String subject, LocalDateTime startsAt, String targetCalendarName,
                        LocalDateTime targetStartsAt) {
    ZonedDateTime zoneAdjustedStartsAt =
        startsAt.atZone(calendars.activeCalendar().getTimeZone().toZoneId());

    List<Event> events =
        calendars.filter(
            e -> e.subject().equals(subject) && e.startsAt().isEqual(zoneAdjustedStartsAt));

    if (events.isEmpty()) {
      throw new IllegalArgumentException("Event not found");
    }

    Calendar targetCalendar = calendars.getCalendar(targetCalendarName);
    Event clonedEvent;
    try {
      clonedEvent = cloneEvent(events.get(0), targetCalendar, targetStartsAt);
    } catch (ClashWithAnExistingEvent e) {
      throw new IllegalArgumentException(e.getMessage());
    }

    targetCalendar.insert(clonedEvent);
  }

  @Override
  public void copyEvents(LocalDateTime startsAt, LocalDateTime endsAt, String targetCalendarName,
                         LocalDate targetStartsAt) {
    ZonedDateTime zoneAdjustedStartsAt =
        startsAt.atZone(calendars.activeCalendar().getTimeZone().toZoneId());
    ZonedDateTime zoneAdjustedEndsAt =
        endsAt.atZone(calendars.activeCalendar().getTimeZone().toZoneId());

    List<Event> events =
        calendars.filter(e -> (
                e.startsAt().isEqual(zoneAdjustedStartsAt)
                    || e.startsAt().isAfter(zoneAdjustedStartsAt)
            ) && (
                e.startsAt().isEqual(zoneAdjustedEndsAt)
                    || e.startsAt().isBefore(zoneAdjustedEndsAt)
            )
        );

    Calendar targetCalendar = calendars.getCalendar(targetCalendarName);
    HashMap<UUID, List<Event>> eventsGroupedBySeriesId = groupEventsBySeriesId(events);
    List<Event> eventsToBeInserted = new ArrayList<>();
    for (UUID seriesId : eventsGroupedBySeriesId.keySet()) {
      List<Event> group = eventsGroupedBySeriesId.get(seriesId);

      try {
        if (group.get(0).weekdays().isEmpty()) {
          eventsToBeInserted.add(
              cloneEvent(group.get(0), targetCalendar, calculateAdjustedTargetStartsAt(
                  group.get(0),
                  targetStartsAt,
                  targetCalendar
              )));
        } else {
          eventsToBeInserted.addAll(cloneSeries(group, targetCalendarName, targetStartsAt));
        }
      } catch (ClashWithAnExistingEvent e) {
        throw new IllegalArgumentException(e.getMessage());
      }
    }

    calendars.getCalendar(targetCalendarName).insertAll(eventsToBeInserted);
  }

  @Override
  public Consumer<View> printEventsInRange(LocalDateTime start, LocalDateTime end) {
    ZoneId currentZoneId = calendars.activeCalendar().getTimeZone().toZoneId();

    List<Event> events = filterEvents(
        event -> (event.endsAt().equals(start.atZone(currentZoneId))
            || event.endsAt().isAfter(
            start.atZone(currentZoneId)
        ))
            && (event.startsAt().equals(end.atZone(currentZoneId))
            || event.startsAt().isBefore(
            end.atZone(currentZoneId))));

    sortEvents(events);

    return view -> {
      for (Event event : events) {
        view.render(
            event.subject()
                + " - "
                + event.startsAt().toLocalDateTime()
                + " - "
                + event.endsAt().toLocalDateTime()
                + System.lineSeparator()
        );
      }
    };
  }

  private List<Event> generateEventsWithSeriesDates(EventBuilder builder,
                                                    List<List<ZonedDateTime>> seriesDates)
      throws ClashWithAnExistingEvent {
    List<Event> events = new ArrayList<>();

    for (List<ZonedDateTime> dateList : seriesDates) {
      Event newEvent =
          builder.startsAt(dateList.get(0)).endsAt(dateList.get(1)).build();
      if (calendars.exists(newEvent)) {
        throw new ClashWithAnExistingEvent(
            "Series clashes with another event on " + dateList.get(0) + " - " + dateList.get(1));
      }
      events.add(newEvent);
    }

    return events;
  }

  private Event findEvent(String subject, ZonedDateTime startsAt, ZonedDateTime endsAt) {
    for (Event event : calendars) {
      if (event.matches(subject, startsAt, endsAt)) {
        return event;
      }
    }
    return null;
  }

  private Event findEventByStartTime(String subject, ZonedDateTime startsAt) {
    for (Event event : calendars) {
      if (event.subject().equals(subject) && event.startsAt().equals(startsAt)) {
        return event;
      }
    }
    return null;
  }

  private Event applyPropertyChangeWithSeriesId(Event event, EditProperty property,
                                                String newValue, UUID seriesId) {
    EventBuilder builder = new EventV1.Builder(event).seriesId(seriesId);

    switch (property) {
      case SUBJECT:
        builder.subject(newValue);
        break;
      case START:
        LocalDateTime newStartDateTime = LocalDateTime.parse(newValue,
            java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));

        ZonedDateTime updatedStart = event.startsAt()
            .withHour(newStartDateTime.getHour())
            .withMinute(newStartDateTime.getMinute());

        builder.startsAt(updatedStart);
        break;
      case END:
        LocalDateTime newEndDateTime = LocalDateTime.parse(newValue,
            java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));

        ZonedDateTime updatedEnd = event.endsAt()
            .withHour(newEndDateTime.getHour())
            .withMinute(newEndDateTime.getMinute());

        builder.endsAt(updatedEnd);
        break;
      case DESCRIPTION:
        builder.description(newValue);
        break;
      case LOCATION:
        builder.location(Location.stringToLocation(newValue.toLowerCase()));
        break;
      case STATUS:
      default:
        builder.status(Status.stringToStatus(newValue.toLowerCase()));
    }

    return builder.build();
  }

  private Event applyChanges(Event baseEvent, Event sourceEvent) {
    return new EventV1.Builder(baseEvent)
        .subject(sourceEvent.subject())
        .description(sourceEvent.description())
        .startsAt(
            baseEvent.startsAt()
                .withHour(sourceEvent.startsAt().getHour())
                .withMinute(sourceEvent.startsAt().getMinute())
        ).endsAt(baseEvent.endsAt()
            .withHour(sourceEvent.endsAt().getHour())
            .withMinute(sourceEvent.endsAt().getMinute())
        ).build();
  }

  private String escape(String value) {
    if (value == null) {
      return "";
    }

    if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
      value = value.replace("\"", "\"\"");
      return "\"" + value + "\"";
    }
    return value;
  }

  /**
   * Method used to write to a file.
   *
   * @param filePath the file path to write to
   * @param content  the content to be written
   */
  protected void writeToFile(String filePath, String content) {
    try (BufferedWriter writer = newWriter(filePath)) {
      writer.write(content);
      writer.flush();
    } catch (IOException e) {
      throw new IllegalStateException(e.getMessage());
    }
  }

  private BufferedWriter newWriter(String filePath) throws IOException {
    return Files.newBufferedWriter(Path.of(filePath));
  }

  private HashMap<UUID, List<Event>> groupEventsBySeriesId(List<Event> events) {
    HashMap<UUID, List<Event>> eventsGroupedBySeriesId = new HashMap<>();
    for (Event event : events) {
      if (eventsGroupedBySeriesId.containsKey(event.seriesId())) {
        eventsGroupedBySeriesId.get(event.seriesId()).add(event);
      } else {
        eventsGroupedBySeriesId.put(event.seriesId(), new ArrayList<>());
        eventsGroupedBySeriesId.get(event.seriesId()).add(event);
      }
    }
    return eventsGroupedBySeriesId;
  }

  private Event cloneEvent(Event event, Calendar targetCalendar, LocalDateTime targetStartsAt)
      throws ClashWithAnExistingEvent {
    ZonedDateTime zoneAdjustedTargetStartsAt =
        targetStartsAt.atZone(
            targetCalendar.getTimeZone().toZoneId());

    EventBuilder builder = new EventV1.Builder(event)
        .startsAt(zoneAdjustedTargetStartsAt)
        .endsAt(
            zoneAdjustedTargetStartsAt.plus(Duration.between(event.startsAt(), event.endsAt())));

    Event result = builder.build();

    if (targetCalendar.exists(result)) {
      throw new ClashWithAnExistingEvent(
          "Event " + event.subject() + " clashes with another event on " + builder.startsAt()
              + " - " + builder.endsAt());
    }

    return result;
  }

  private List<Event> cloneSeries(List<Event> events, String targetCalendarName,
                                  LocalDate targetStartsAt) throws ClashWithAnExistingEvent {
    String activeCalendarName = calendars.activeCalendarName();
    calendars.setActiveCalendar(targetCalendarName);

    try {
      TimeZone targetTimeZone = calendars.activeCalendar().getTimeZone();

      Event sourceEvent = events.get(0);
      EventBuilder eventBuilder = new EventV1.Builder(sourceEvent).seriesId(UUID.randomUUID());
      eventBuilder.startsAt(calculateAdjustedTargetStartsAt(sourceEvent, targetStartsAt,
          calendars.activeCalendar()).atZone(targetTimeZone.toZoneId()));
      eventBuilder.endsAt(
          eventBuilder.startsAt()
              .plus(Duration.between(sourceEvent.startsAt(), sourceEvent.endsAt()))
      );

      Event baseEvent = eventBuilder.build();
      if (!baseEvent.startsAt().toLocalDate().isEqual(baseEvent.endsAt().toLocalDate())) {
        throw new IllegalArgumentException(
            "Event in series " + baseEvent.subject() + " spans multiple days");
      }

      List<List<ZonedDateTime>> seriesDates =
          SeriesDatesGenerator.generate(baseEvent.startsAt(), baseEvent.endsAt(),
              sourceEvent.weekdays(),
              events.size());

      return generateEventsWithSeriesDates(eventBuilder, seriesDates);
    } finally {
      calendars.setActiveCalendar(activeCalendarName);
    }
  }

  private void adjustBuilderTimezone(EventBuilder builder) {
    builder.startsAt(
        builder.startsAt().withZoneSameLocal(calendars.activeCalendar().getTimeZone().toZoneId())
    );
    builder.endsAt(
        builder.endsAt().withZoneSameLocal(calendars.activeCalendar().getTimeZone().toZoneId())
    );
  }

  private LocalDateTime calculateAdjustedTargetStartsAt(Event event, LocalDate targetStartsAt,
                                                        Calendar targetCalendar) {
    ZonedDateTime zoneAdjustedStartsAt = event.startsAt().withZoneSameInstant(
        targetCalendar.getTimeZone().toZoneId()
    );

    if (zoneAdjustedStartsAt.toLocalDate().isEqual(event.startsAt().toLocalDate())) {
      return targetStartsAt.atTime(zoneAdjustedStartsAt.toLocalTime());
    }

    return targetStartsAt.minusDays(1).atTime(zoneAdjustedStartsAt.toLocalTime());
  }

  private void sortEvents(List<Event> events) {
    events.sort((o1, o2) -> {
      if (o1.startsAt().isBefore(o2.startsAt())) {
        return -1;
      } else if (o1.startsAt().equals(o2.startsAt())) {
        if (o1.endsAt().isBefore(o2.endsAt())) {
          return -1;
        } else if (o1.endsAt().equals(o2.endsAt())) {
          return o1.subject().compareTo(o2.subject());
        } else {
          return 1;
        }
      } else {
        return 1;
      }
    });
  }
}
