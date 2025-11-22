package calendar.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.function.Predicate;

/**
 * This class represents the calendars class which holds all the calendar objects and
 * implements the repository interface.
 */
public class Calendars implements Repository {
  private final Map<String, Calendar> calendars;
  private String activeCalendarName;

  /**
   * Constructor for calendars object.
   */
  public Calendars() {
    this.calendars = new HashMap<>();
  }

  /**
   * This method sets the active calendar.
   *
   * @param name the name of the calendar to be set as active calendar.
   */
  public void setActiveCalendar(String name) {
    if (!this.calendars.containsKey(name)) {
      throw new IllegalArgumentException("Calendar " + name + " does not exist");
    }

    this.activeCalendarName = name;
  }

  /**
   * Returns the active calendar.
   *
   * @return the active calendar
   */
  public Calendar activeCalendar() {
    if (activeCalendarName == null) {
      throw new IllegalStateException("No active calendar found");
    }

    return this.calendars.get(activeCalendarName);
  }

  /**
   * Returns the name active calendar.
   *
   * @return active calendar name
   */
  public String activeCalendarName() {
    return activeCalendarName;
  }

  /**
   * Method to create a new calendar.
   *
   * @param name the name of the calendar
   * @param timeZone the timezone of the calendar
   */
  public void createCalendar(String name, TimeZone timeZone) {
    if (this.calendars.containsKey(name)) {
      throw new IllegalArgumentException("Calendar " + name + " already exists");
    }

    this.calendars.put(name, new CalendarImpl(timeZone));
  }

  /**
   * Returns the calendar with given name.
   *
   * @param name the name of the calendar to be returned
   * @return calendar with given name
   */
  public Calendar getCalendar(String name) {
    if (!this.calendars.containsKey(name)) {
      throw new IllegalArgumentException("Calendar " + name + " does not exist");
    }

    return this.calendars.get(name);
  }

  public List<String> getCalendars() {
    return new ArrayList<>(calendars.keySet());
  }

  /**
   * Method used to rename a calendar.
   *
   * @param oldName old name of calendar to be updated
   * @param newName new name of calendar
   */
  public void renameCalendar(String oldName, String newName) {
    if (!calendars.containsKey(oldName)) {
      throw new IllegalArgumentException("Calendar " + oldName + " does not exist");
    }
    if (calendars.containsKey(newName)) {
      throw new IllegalArgumentException("Calendar " + newName + " already exists");
    }

    Calendar cal = calendars.remove(oldName);
    calendars.put(newName, cal);

    if (oldName.equals(activeCalendarName)) {
      activeCalendarName = newName;
    }
  }

  /**
   * Method used to update the timezone odf a calendar.
   *
   * @param name name of the calendar to be updated
   * @param newTimeZone new timezone value
   */
  public void updateCalendarTimezone(String name, TimeZone newTimeZone) {
    if (!calendars.containsKey(name)) {
      throw new IllegalArgumentException("Calendar " + name + " does not exist");
    }

    Calendar oldCal = calendars.get(name);
    CalendarImpl newCal = new CalendarImpl(newTimeZone);

    for (Event e : oldCal) {
      EventBuilder b = new EventV1.Builder(e).seriesId(e.seriesId());

      b.startsAt(e.startsAt().withZoneSameInstant(newTimeZone.toZoneId()));
      b.endsAt(e.endsAt().withZoneSameInstant(newTimeZone.toZoneId()));

      newCal.insert(b.build());
    }

    calendars.put(name, newCal);
  }

  @Override
  public boolean exists(Event event) {
    if (activeCalendarName == null) {
      throw new IllegalStateException("No active calendar has been set");
    }

    return activeCalendar().exists(event);
  }

  @Override
  public void insert(Event event) {
    if (activeCalendarName == null) {
      throw new IllegalStateException("No active calendar has been set");
    }

    activeCalendar().insert(event);
  }

  @Override
  public void insertAll(List<Event> events) {
    if (activeCalendarName == null) {
      throw new IllegalStateException("No active calendar has been set");
    }

    activeCalendar().insertAll(events);
  }

  @Override
  public void delete(Event event) {
    if (activeCalendarName == null) {
      throw new IllegalStateException("No active calendar has been set");
    }

    activeCalendar().delete(event);
  }

  @Override
  public List<Event> filter(Predicate<Event> predicate) {
    if (activeCalendarName == null) {
      throw new IllegalStateException("No active calendar has been set");
    }

    return activeCalendar().filter(predicate);
  }

  @Override
  public Iterator<Event> iterator() {
    if (activeCalendarName == null) {
      throw new IllegalStateException("No active calendar has been set");
    }

    return activeCalendar().iterator();
  }
}
