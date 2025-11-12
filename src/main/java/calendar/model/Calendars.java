package calendar.model;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.function.Predicate;

public class Calendars implements Repository {
  private final Map<String, Calendar> calendars;
  private String activeCalendarName;

  public Calendars() {
    this.calendars = new HashMap<>();
  }

  public void setActiveCalendar(String name) {
    if (!this.calendars.containsKey(name)) {
      throw new IllegalArgumentException("Calendar " + name + " does not exist");
    }

    this.activeCalendarName = name;
  }

  public Calendar activeCalendar() {
    if (activeCalendarName == null) {
      throw new IllegalArgumentException("No active calendar found");
    }

    return this.calendars.get(activeCalendarName);
  }

  public String activeCalendarName() {
    return activeCalendarName;
  }

  public void createCalendar(String name, TimeZone timeZone) {
    if (this.calendars.containsKey(name)) {
      throw new IllegalArgumentException("Calendar " + name + " already exists");
    }

    this.calendars.put(name, new CalendarImpl(timeZone));
  }

  public Calendar getCalendar(String name) {
    if (!this.calendars.containsKey(name)) {
      throw new IllegalArgumentException("Calendar " + name + " does not exist");
    }

    return this.calendars.get(name);
  }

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

  public void updateCalendarTimezone(String name, TimeZone newTimeZone) {
    if (!calendars.containsKey(name)) {
      throw new IllegalArgumentException("Calendar " + name + " does not exist");
    }

    Calendar oldCal = calendars.get(name);
    CalendarImpl newCal = new CalendarImpl(newTimeZone);

    // New (adjust each event to the new timezone BEFORE inserting)
    for (Event e : oldCal) {
      EventBuilder b = new EventV1.Builder(e).seriesId(e.seriesId());

      // Preserve the instant in time; only change the zone representation
      b.startsAt(e.startsAt().withZoneSameInstant(newTimeZone.toZoneId()));
      b.endsAt(e.endsAt().withZoneSameInstant(newTimeZone.toZoneId()));

      newCal.insert(b.build());
    }

    calendars.put(name, newCal);
    // activeCalendarName stays the same string key (name).
  }

  @Override
  public boolean exists(Event event) {
    if (activeCalendarName == null) {
      throw new IllegalArgumentException("No active calendar has been set");
    }

    return activeCalendar().exists(event);
  }

  @Override
  public void insert(Event event) {
    if (activeCalendarName == null) {
      throw new IllegalArgumentException("No active calendar has been set");
    }

    activeCalendar().insert(event);
  }

  @Override
  public void insertAll(List<Event> events) {
    if (activeCalendarName == null) {
      throw new IllegalArgumentException("No active calendar has been set");
    }

    activeCalendar().insertAll(events);
  }

  @Override
  public void delete(Event event) {
    if (activeCalendarName == null) {
      throw new IllegalArgumentException("No active calendar has been set");
    }

    activeCalendar().delete(event);
  }

  @Override
  public List<Event> filter(Predicate<Event> predicate) {
    if (activeCalendarName == null) {
      throw new IllegalArgumentException("No active calendar has been set");
    }

    return activeCalendar().filter(predicate);
  }

  @Override
  public Iterator<Event> iterator() {
    if (activeCalendarName == null) {
      throw new IllegalArgumentException("No active calendar has been set");
    }

    return activeCalendar().iterator();
  }
}
