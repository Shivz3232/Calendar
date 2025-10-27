package calendar.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;

public class Repository implements IRepository {
  private final HashSet<IEvent> events;

  public Repository() {
    events = new HashSet<>();
  }

  @Override
  public int count() {
    return events.size();
  }

  @Override
  public boolean exists(IEvent event) {
    return events.contains(event);
  }

  @Override
  public void insert(IEvent event) {
    events.add(event);
  }

  @Override
  public void insertAll(List<IEvent> newEvents) {
    events.addAll(newEvents);
  }

  @Override
  public void delete(IEvent event) {
    if (!events.contains(event)) {
      throw new IllegalArgumentException("Event not found");
    }

    events.remove(event);
  }

  @Override
  public List<IEvent> filter(Predicate<IEvent> predicate) {
    List<IEvent> result = new ArrayList<>();

    for (IEvent event : events) {
      if (predicate.test(event)) {
        result.add(event);
      }
    }

    return result;
  }

  @Override
  public Iterator<IEvent> iterator() {
    return events.iterator();
  }
}
