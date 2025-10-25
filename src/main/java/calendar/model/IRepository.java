package calendar.model;

import java.util.Iterator;

public interface IRepository extends Iterable<IEvent> {
  int count();
  boolean exists(IEvent event);
  void insert(IEvent event);
  void delete(IEvent event);
}
