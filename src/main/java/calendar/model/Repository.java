package calendar.model;

import java.util.HashSet;
import java.util.Iterator;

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
  public void delete(IEvent event) {
    if (!events.contains(event)) {
      throw new IllegalArgumentException("Event not found");
    }

    events.remove(event);
  }

  @Override
  public Iterator<IEvent> iterator() {
    return events.iterator();
  }
}
