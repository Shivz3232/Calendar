package calendar.model;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.TimeZone;
import java.util.function.Predicate;

/**
 * This class represents a calendar implementation which implements the calendar interface.
 */
public class CalendarImpl implements Calendar {
  private final TimeZone timeZone;
  private final Repository repository;

  /**
   * Constructor for calendar implementation object.
   *
   * @param timeZone the timezone of the calendar.
   */
  public CalendarImpl(TimeZone timeZone) {
    this.timeZone = Objects.requireNonNull(timeZone);
    this.repository = new InMemRepository();
  }

  @Override
  public TimeZone getTimeZone() {
    return timeZone;
  }

  @Override
  public boolean exists(Event event) {
    return repository.exists(event);
  }

  @Override
  public void insert(Event event) {
    repository.insert(timeZoneAdjustedEvent(event));
  }

  @Override
  public void insertAll(List<Event> events) {
    List<Event> timezoneAdjustedEvents = new ArrayList<>();

    for (Event event : events) {
      timezoneAdjustedEvents.add(timeZoneAdjustedEvent(event));
    }

    repository.insertAll(timezoneAdjustedEvents);
  }

  @Override
  public void delete(Event event) {
    repository.delete(event);
  }

  @Override
  public List<Event> filter(Predicate<Event> predicate) {
    return repository.filter(predicate);
  }

  @Override
  public Iterator<Event> iterator() {
    return repository.iterator();
  }

  private Event timeZoneAdjustedEvent(Event event) {
    EventBuilder builder = new EventV1.Builder(event).seriesId(event.seriesId());

    builder.startsAt(
        Objects.requireNonNull(builder.startsAt()).withZoneSameLocal(timeZone.toZoneId()));
    builder.endsAt(
        Objects.requireNonNull(builder.endsAt()).withZoneSameLocal(timeZone.toZoneId()));

    return builder.build();
  }
}
