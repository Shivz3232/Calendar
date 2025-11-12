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
    return repository.exists(event);
  }

  @Override
  public void insert(Event event) {
    repository.insert(event);
  }

  @Override
  public void insertAll(List<Event> events) {
    repository.insertAll(events);
  }

  @Override
  public void delete(Event event) {
    repository.delete(event);
  }

  @Override
  public List<Event> filter(Predicate<Event> predicate) {
    List<Event> filtered = repository.filter(predicate);
    List<Event> adjusted = new ArrayList<>(filtered.size());
    for (Event e : filtered) {
      adjusted.add(timeZoneAdjustedEvent(e));
    }
    return adjusted;
  }

  @Override
  public Iterator<Event> iterator() {
    Iterator<Event> baseIterator = repository.iterator();
    return new Iterator<Event>() {
      @Override
      public boolean hasNext() {
        return baseIterator.hasNext();
      }

      @Override
      public Event next() {
        Event original = baseIterator.next();
        return timeZoneAdjustedEvent(original);
      }
    };
  }

  private Event timeZoneAdjustedEvent(Event event) {
    EventBuilder builder = new EventV1.Builder(event).seriesId(event.seriesId());

    ZonedDateTime z = builder.startsAt().withZoneSameInstant(timeZone.toZoneId());
    z.withZoneSameInstant(TimeZone.getDefault().toZoneId());

    builder.startsAt(
        Objects.requireNonNull(builder.startsAt()).withZoneSameInstant(timeZone.toZoneId()));
    builder.endsAt(
        Objects.requireNonNull(builder.endsAt()).withZoneSameInstant(timeZone.toZoneId()));

    return builder.build();
  }
}
