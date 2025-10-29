package calendar.model;

import calendar.controller.commands.EditProperty;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

public interface Model {
  void createEvent(Consumer<EventV1.Builder> consumer);

  void createEventSeries(Consumer<EventV1.Builder> consumer, HashSet<DayOfWeek> weekdays,
                         int repetition);

  void createEventSeries(Consumer<EventV1.Builder> consumer, HashSet<DayOfWeek> weekdays,
                         LocalDate repeatUntil);

  List<Event> filterEvents(Predicate<Event> predicate);

  Iterable<Event> allEvents();

  void editEvent(EditProperty property, Event targetEvent, String newValue);

  void editEventsForward(EditProperty property, Event targetEvent, String newValue);

  void editEventSeries(EditProperty property, Event targetEvent, String newValue);
}
