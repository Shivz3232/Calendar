package calendar.model;

import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;

public interface IRepository extends Iterable<IEvent> {
  int count();
  boolean exists(IEvent event);
  void insert(IEvent event);
  void insertAll(List<IEvent> events);
  void delete(IEvent event);
  List<IEvent> filter(Predicate<IEvent> predicate);
}
