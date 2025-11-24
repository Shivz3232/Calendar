package calendar.model;

import calendar.controller.textual.commands.EditProperty;
import calendar.controller.textual.commands.ShowStatus;
import calendar.view.textual.View;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.TimeZone;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * This interface represents the model used by the calendar.
 */
public interface Model {
  /**
   * A method to create a single event.
   *
   * @param consumer A consumer that consumes the event builder to build the event to be created.
   */
  void createEvent(Consumer<EventBuilder> consumer);

  /**
   * A method to create a series of events that repeat a certain number of times on given weekdays.
   *
   * @param consumer   A consumer that consumes the event builder to build the event to be created.
   * @param weekdays   A HashSet of the weekdays the event should repeat on.
   * @param repetition The integer number of times the event should repeat.
   */
  void createEventSeries(Consumer<EventBuilder> consumer, HashSet<DayOfWeek> weekdays,
                         int repetition);

  /**
   * A method to create a series of events that repeat until a given timestamp on given weekdays.
   *
   * @param consumer    A consumer that consumes the event builder to build the event to be created.
   * @param weekdays    A HashSet of the weekdays the event should repeat on.
   * @param repeatUntil The LocalDateTime timestamp until which the event should repeat.
   */
  void createEventSeries(Consumer<EventBuilder> consumer, HashSet<DayOfWeek> weekdays,
                         LocalDate repeatUntil);

  /**
   * A method to find all events that satisfy a given criteria.
   *
   * @param predicate The criteria wrapped in a Predicate function.
   * @return A list of events satisfying the given criteria.
   */
  List<Event> filterEvents(Predicate<Event> predicate);

  /**
   * This method allows to go over all the events.
   *
   * @return An iterable that iterates over all the events.
   */
  Iterable<Event> allEvents();

  /**
   * Edit a single event instance.
   *
   * @param targetEvent The original instance.
   * @param updatedEvent An event to source the new details from.
   */
  void editEvent(Event targetEvent, Event updatedEvent);

  /**
   * Edit a single event instance.
   *
   * @param property    The property to edit
   * @param targetEvent The event to find and edit
   * @param newValue    The new value for the property
   */
  void editEvent(EditProperty property, Event targetEvent, String newValue);

  /**
   * This method allows for carrying out editing of all events forward from a base event
   * using the details from an updated event.
   *
   * @param targetEvent The original event.
   * @param updatedEvent The event containing all the new details.
   */
  void editEventsForward(Event targetEvent, Event updatedEvent);

  /**
   * Edit this event and all future events in the series.
   *
   * @param property    The property to edit
   * @param targetEvent The event to find (identifies the series and starting point)
   * @param newValue    The new value for the property
   */
  void editEventsForward(EditProperty property, Event targetEvent, String newValue);

  /**
   * This method allows for carrying out editing an event series given a base and an updated event
   * containing the new details.
   *
   * @param targetEvent  The original event.
   * @param updatedEvent The event containing all the details.
   */
  void editEventSeries(Event targetEvent, Event updatedEvent);

  /**
   * Edit all events in the series.
   *
   * @param property    The property to edit
   * @param targetEvent The event to find (identifies the series)
   * @param newValue    The new value for the property
   */
  void editEventSeries(EditProperty property, Event targetEvent, String newValue);

  /**
   * Get the user's status (busy or available) at a given date and time.
   *
   * @param dateTime The date and time to check
   * @return Status enum indicating BUSY or AVAILABLE
   */
  ShowStatus showStatus(LocalDateTime dateTime);

  /**
   * Method to export calendar in csv format.
   *
   * @param filePath the filepath to be exported to
   */
  void exportToCsv(String filePath);

  /**
   * Method to export calendar in ical format.
   *
   * @param filePath the filepath to be exported to
   */
  void exportToIcal(String filePath);

  /**
   * This method help retrieve the list of calendars currently managed by the model.
   *
   * @return A list of calendar names.
   */
  List<String> getCalendars();

  /**
   * A method to retrieve all the events within a range.
   *
   * <p>This method doesn't require the inputs to have zone info.
   *
   * @param start The startsAt argument.
   * @param end The endsAt argument.
   * @return A list of events falling strictly within this range.
   */
  List<Event> eventsInRange(LocalDateTime start, LocalDateTime end);

  /**
   * Method used to use a calendar.
   *
   * @param calendarName name of the calendar
   */
  void useCalendar(String calendarName);

  /**
   * Method used to create a new calendar.
   *
   * @param calendarName name of the calendar
   * @param timeZone timezone of the calendar
   */
  void createCalendar(String calendarName, TimeZone timeZone);

  /**
   * Method used to copy single event from one calenar to another.
   *
   * @param subject subject of the event
   * @param startsAt start timestamp of the event
   * @param targetCalendarName name of calendar to copy to
   * @param targetStartsAt timestamp in target calendar to begin copying from
   */
  void copyEvent(String subject, LocalDateTime startsAt,
                 String targetCalendarName, LocalDateTime targetStartsAt);

  /**
   * Method used to copy events from one calendar to another.
   *
   * @param startsAt timestamp of start event
   * @param endsAt timestamp of last event
   * @param targetCalendarName name of calendar to copy to
   * @param targetStartsAt timestamp in target calendar to begin copying from
   */
  void copyEvents(LocalDateTime startsAt, LocalDateTime endsAt,
                  String targetCalendarName, LocalDate targetStartsAt);

  /**
   * Method used to rename a calendar.
   *
   * @param oldName old name of the calendar
   * @param newName the new name of the calendar
   */
  void renameCalendar(String oldName, String newName);

  /**
   * Method used to update calendar time zone.
   *
   * @param calendarName the name of the calendar to be updated
   * @param newTimeZone the new time zone value
   */
  void updateCalendarTimezone(String calendarName, TimeZone newTimeZone);

  /**
   * This method allows the controller to get all the events in a time range rendered to a view.
   *
   * @param start The starting point of time range.
   * @param end The ending point of time range.
   * @return A consumer that consumer a View.
   */
  Consumer<View> printEventsInRange(LocalDateTime start, LocalDateTime end);
}