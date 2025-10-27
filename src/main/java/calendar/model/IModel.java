package calendar.model;

import calendar.model.event.Event;
import calendar.controller.commands.EditProperty;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

public interface IModel {
  void createEvent(Consumer<Event.Builder> consumer);

  void createEventSeries(Consumer<Event.Builder> consumer, HashSet<DayOfWeek> weekdays,
                         int repetition);

  void createEventSeries(Consumer<Event.Builder> consumer, HashSet<DayOfWeek> weekdays,
                         LocalDate repeatUntil);

  List<IEvent> filterEvents(Predicate<IEvent> predicate);

  IEvent updateEvent(IEvent event);

  void deleteEvent(IEvent event);

  IEvent getEvent(IEvent event);

  Iterator<IEvent> allEvents(LocalDateTime startDate, LocalDateTime endDate);

  String exportEvents(Date startDate, Date endDate);

  void editEvent(EditProperty property, IEvent targetEvent, String newValue);

  void editEventsForward(EditProperty property, IEvent targetEvent, String newValue);

  void editEventSeries(EditProperty property, IEvent targetEvent, String newValue);
}
