package calendar.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;

public interface IModel {
  void createEvent(IEvent event);
  void createEventSeries(IEvent event, HashSet<DayOfWeek> weekdays, int repetition);
  void createEventSeries(IEvent event, HashSet<DayOfWeek> weekdays, LocalDate repeatUntil);
  IEvent updateEvent(IEvent event);
  void deleteEvent(IEvent event);
  IEvent getEvent(IEvent event);
  Iterator<IEvent> allEvents(LocalDateTime startDate, LocalDateTime endDate);
  String exportEvents(Date startDate, Date endDate);
}
