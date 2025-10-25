package calendar.model;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Iterator;

public interface IModel {
  IEvent createEvent(IEvent event);
  IEvent updateEvent(IEvent event);
  void deleteEvent(IEvent event);
  IEvent getEvent(IEvent event);
  Iterator<IEvent> allEvents(LocalDateTime startDate, LocalDateTime endDate);
  String exportEvents(Date startDate, Date endDate);
}
