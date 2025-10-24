package calendar.model;

import java.util.Date;

public interface IModel {
  IEvent createEvent(IEvent event);
  IEvent updateEvent(IEvent event);
  void deleteEvent(IEvent event);
  IEvent getEvent(IEvent event);
  IEvent[] getEvents(Date startDate, Date endDate);
  String exportEvents(Date startDate, Date endDate);
}
