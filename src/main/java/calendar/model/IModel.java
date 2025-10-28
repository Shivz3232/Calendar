package calendar.model;

import calendar.controller.commands.EditProperty;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashSet;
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

  Iterable<IEvent> allEvents();

  void editEvent(EditProperty property, IEvent targetEvent, String newValue);

  void editEventsForward(EditProperty property, IEvent targetEvent, String newValue);

  void editEventSeries(EditProperty property, IEvent targetEvent, String newValue);
}
