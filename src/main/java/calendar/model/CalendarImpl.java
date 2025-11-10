package calendar.model;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.TimeZone;
import java.util.function.Predicate;

public class CalendarImpl implements Calendar {
  private final TimeZone timeZone;
  private final Repository repository;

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
    return repository.exists(timeZoneAdjustedEvent(event));
  }

  @Override
  public void insert(Event event) {
    repository.insert(timeZoneAdjustedEvent(event));
  }

  @Override
  public void insertAll(List<Event> events) {
    List<Event> timeZoneAdjustedEvents = new ArrayList<>();
    for (Event event : events) {
      timeZoneAdjustedEvents.add(timeZoneAdjustedEvent(event));
    }
    repository.insertAll(timeZoneAdjustedEvents);
  }

  @Override
  public void delete(Event event) {
    repository.delete(timeZoneAdjustedEvent(event));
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
    EventBuilder builder = new EventV1.Builder(event);

    ZonedDateTime z = builder.startsAt().withZoneSameInstant(timeZone.toZoneId());
    z.withZoneSameInstant(TimeZone.getDefault().toZoneId());

    builder.startsAt(
        Objects.requireNonNull(builder.startsAt()).withZoneSameInstant(timeZone.toZoneId()));
    builder.endsAt(
        Objects.requireNonNull(builder.endsAt()).withZoneSameInstant(timeZone.toZoneId()));

    return builder.build();
  }
}
