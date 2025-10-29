package calendar.model;

import java.util.List;
import java.util.function.Predicate;

public interface Repository extends Iterable<Event> {
  boolean exists(Event event);

  void insert(Event event);

  void insertAll(List<Event> events);

  void delete(Event event);

  List<Event> filter(Predicate<Event> predicate);
}
