package calendar.model;

import calendar.controller.commands.EditProperty;
import calendar.model.event.Event;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class Model implements IModel {
  private final IRepository repository;

  public Model() {
    repository = new Repository();
  }

  @Override
  public void createEvent(Consumer<Event.Builder> consumer) {
    IEvent event = buildAndValidateEvent(consumer);

    if (repository.exists(event)) {
      throw new IllegalArgumentException("Event already exists");
    }

    repository.insert(event);
  }

  @Override
  public void createEventSeries(Consumer<Event.Builder> consumer, HashSet<DayOfWeek> weekdays,
                                int repetition) {
    IEvent event = buildAndValidateEvent(consumer);

    if (!event.startsAt().toLocalDate().isEqual(event.endsAt().toLocalDate())) {
      throw new IllegalArgumentException("Event in a series cannot span more than 24 hours");
    }

    if (weekdays == null || weekdays.isEmpty()) {
      throw new IllegalArgumentException("Weekdays cannot be empty");
    }

    if (repetition <= 0) {
      throw new IllegalArgumentException("Invalid repetition");
    }

    List<DayOfWeek> sortedWeekDays = new ArrayList<>(weekdays);
    sortedWeekDays.sort(Comparator.comparingInt(DayOfWeek::getValue));

    int daysToAdvance;
    DayOfWeek closestFutureDayOfWeek =
        getClosestFutureDayOfWeek(event.startsAt().getDayOfWeek(), sortedWeekDays);
    if (closestFutureDayOfWeek.getValue() < event.startsAt().getDayOfWeek().getValue()) {
      daysToAdvance =
          7 - (event.startsAt().getDayOfWeek().getValue() - closestFutureDayOfWeek.getValue());
    } else if (closestFutureDayOfWeek == event.startsAt().getDayOfWeek()) {
      daysToAdvance = 0;
    } else {
      daysToAdvance =
          closestFutureDayOfWeek.getValue() - event.startsAt().getDayOfWeek().getValue();
    }

    int count = 0;
    int marker = sortedWeekDays.indexOf(closestFutureDayOfWeek);
    LocalDateTime startsAt = event.startsAt().plusDays(daysToAdvance);
    LocalDateTime endsAt = event.endsAt().plusDays(daysToAdvance);

    List<IEvent> eventsToBeInserted = new ArrayList<>();
    Event.Builder builder = new Event.Builder();
    builder.subject(event.subject());
    builder.description(event.description());
    for (; count < repetition; count++) {
      for (IEvent e : repository) {
        if (Objects.equals(e.subject(), event.subject()) && e.startsAt().equals(startsAt) &&
            e.endsAt().equals(endsAt)) {
          throw new IllegalArgumentException("Event series clashes with another event");
        }
      }

      builder.startsAt(startsAt);
      builder.endsAt(endsAt);
      eventsToBeInserted.add(builder.build());

      int nextMarker = (marker + 1) % sortedWeekDays.size();

      if (nextMarker < marker) {
        daysToAdvance =
            7 - (sortedWeekDays.get(marker).getValue() - sortedWeekDays.get(nextMarker).getValue());
      } else if (nextMarker == marker) {
        daysToAdvance = 7;
      } else {
        daysToAdvance =
            sortedWeekDays.get(nextMarker).getValue() - sortedWeekDays.get(marker).getValue();
      }

      marker = nextMarker;
      startsAt = startsAt.plusDays(daysToAdvance);
      endsAt = endsAt.plusDays(daysToAdvance);
    }

    for (IEvent e : eventsToBeInserted) {
      repository.insert(e);
    }
  }

  @Override
  public void createEventSeries(Consumer<Event.Builder> consumer, HashSet<DayOfWeek> weekdays,
                                LocalDate repeatUntil) {
    IEvent event = buildAndValidateEvent(consumer);

    if (!event.startsAt().toLocalDate().isEqual(event.endsAt().toLocalDate())) {
      throw new IllegalArgumentException("Event in a series cannot span more than 24 hours");
    }

    if (weekdays.isEmpty()) {
      throw new IllegalArgumentException("Weekdays cannot be empty");
    }

    if (repeatUntil == null) {
      throw new IllegalArgumentException("RepeatUntil cannot be null");
    }

    if (repeatUntil.isBefore(event.endsAt().toLocalDate())) {
      throw new IllegalArgumentException("RepeatUntil cannot be before endsAt");
    }

    List<DayOfWeek> sortedWeekDays = new ArrayList<>(weekdays);
    sortedWeekDays.sort(Comparator.comparingInt(DayOfWeek::getValue));

    int daysToAdvance;
    DayOfWeek closestFutureDayOfWeek =
        getClosestFutureDayOfWeek(event.startsAt().getDayOfWeek(), sortedWeekDays);
    if (closestFutureDayOfWeek.getValue() < event.startsAt().getDayOfWeek().getValue()) {
      daysToAdvance =
          7 - (event.startsAt().getDayOfWeek().getValue() - closestFutureDayOfWeek.getValue());
    } else if (closestFutureDayOfWeek == event.startsAt().getDayOfWeek()) {
      daysToAdvance = 0;
    } else {
      daysToAdvance =
          closestFutureDayOfWeek.getValue() - event.startsAt().getDayOfWeek().getValue();
    }

    int marker = sortedWeekDays.indexOf(closestFutureDayOfWeek);
    LocalDateTime startsAt = event.startsAt().plusDays(daysToAdvance);
    LocalDateTime endsAt = event.endsAt().plusDays(daysToAdvance);

    List<IEvent> eventsToBeInserted = new ArrayList<>();
    Event.Builder builder = new Event.Builder();
    builder.subject(event.subject());
    builder.description(event.description());
    while (repeatUntil.isEqual(endsAt.toLocalDate()) || repeatUntil.isAfter(endsAt.toLocalDate())) {
      for (IEvent e : repository) {
        if (Objects.equals(e.subject(), event.subject()) && e.startsAt().equals(startsAt) &&
            e.endsAt().equals(endsAt)) {
          throw new IllegalArgumentException("Event series clashes with another event");
        }
      }

      builder.startsAt(startsAt);
      builder.endsAt(endsAt);
      eventsToBeInserted.add(builder.build());

      int nextMarker = (marker + 1) % sortedWeekDays.size();

      if (nextMarker < marker) {
        daysToAdvance =
            7 - (sortedWeekDays.get(marker).getValue() - sortedWeekDays.get(nextMarker).getValue());
      } else if (nextMarker == marker) {
        daysToAdvance = 7;
      } else {
        daysToAdvance =
            sortedWeekDays.get(nextMarker).getValue() - sortedWeekDays.get(marker).getValue();
      }

      marker = nextMarker;
      startsAt = startsAt.plusDays(daysToAdvance);
      endsAt = endsAt.plusDays(daysToAdvance);
    }

    for (IEvent e : eventsToBeInserted) {
      repository.insert(e);
    }
  }

  @Override
  public List<IEvent> filterEvents(Predicate<IEvent> predicate) {
    return repository.filter(predicate);
  }

  @Override
  public IEvent updateEvent(IEvent event) {
    return null;
  }

  @Override
  public void deleteEvent(IEvent event) {
    repository.delete(event);
  }

  @Override
  public IEvent getEvent(IEvent event) {
    if (repository.exists(event)) {
      return event;
    }

    return null;
  }

  @Override
  public Iterator<IEvent> allEvents(LocalDateTime startDate, LocalDateTime endDate) {
    return repository.iterator();
  }

  @Override
  public String exportEvents(Date startDate, Date endDate) {
    return "";
  }

  private IEvent buildAndValidateEvent(Consumer<Event.Builder> consumer) {
    Event.Builder builder = new Event.Builder();
    consumer.accept(builder);
    IEvent event = builder.build();
    validateEvent(event);
    return event;
  }

  private void validateEvent(IEvent event) {
    return;
  }


  private DayOfWeek getClosestFutureDayOfWeek(DayOfWeek weekday, List<DayOfWeek> sortedWeekDays) {
    DayOfWeek result = null;
    for (DayOfWeek sortedWeekDay : sortedWeekDays) {
      if (sortedWeekDay.getValue() >= weekday.getValue()) {
        result = sortedWeekDay;
        break;
      }
    }

    if (result == null) {
      result = sortedWeekDays.get(0);
    }

    return result;
  }

  @Override
  public void editEvent(EditProperty property, IEvent targetEvent, String newValue) {
    // Find the actual event in the repository using matches()
    IEvent foundEvent = findEvent(targetEvent.subject(), targetEvent.startsAt(), targetEvent.endsAt());

    if (foundEvent == null) {
      throw new IllegalArgumentException("Event not found");
    }

    repository.delete(foundEvent);
    IEvent modifiedEvent = applyPropertyChange(foundEvent, property, newValue);
    repository.insert(modifiedEvent);
  }

  /**
   @Override
   public void editEventsForward(EditProperty property, IEvent targetEvent, String newValue) {
   // Find by subject and start time only
   IEvent foundEvent = findEventByStartTime(targetEvent.subject(), targetEvent.startsAt());

   if (foundEvent == null) {
   throw new IllegalArgumentException("Event not found");
   }

   // Rest of the implementation stays the same...
   if (foundEvent.weekdays().isEmpty()) {
   editEvent(property, foundEvent, newValue);
   return;
   }

   repository.delete(foundEvent);

   if (foundEvent.startsAt().isBefore(targetEvent.startsAt())) {
   IEvent earlierSeries = createSeriesEndingBefore(foundEvent, targetEvent.startsAt());
   repository.insert(earlierSeries);
   }

   IEvent modifiedSeries = createSeriesStartingFrom(foundEvent, targetEvent.startsAt());
   modifiedSeries = applyPropertyChange(modifiedSeries, property, newValue);
   repository.insert(modifiedSeries);
   }

   @Override
   public void editEventSeries(EditProperty property, IEvent targetEvent, String newValue) {
   IEvent foundEvent = findEventByStartTime(targetEvent.subject(), targetEvent.startsAt());

   if (foundEvent == null) {
   throw new IllegalArgumentException("Event not found");
   }

   repository.delete(foundEvent);
   IEvent modifiedEvent = applyPropertyChange(foundEvent, property, newValue);
   repository.insert(modifiedEvent);
   }

  **/

  public void editEventsForward(EditProperty property, IEvent targetEvent, String newValue){
    return;
  }

  public void editEventSeries(EditProperty property, IEvent targetEvent, String newValue){
    return;
  }

  // Helper methods

  private IEvent findEvent(String subject, LocalDateTime startsAt, LocalDateTime endsAt) {
    for (IEvent event : repository) {
      if (event.matches(subject, startsAt, endsAt)) {
        return event;
      }
    }
    return null;
  }

  private IEvent findEventByStartTime(String subject, LocalDateTime startsAt) {
    for (IEvent event : repository) {
      if (event.subject().equals(subject) && event.startsAt().equals(startsAt)) {
        return event;
      }
    }
    return null;
  }

  private IEvent applyPropertyChange(IEvent event, EditProperty property, String newValue) {
    Event.EventBuilder builder = new Event.EventBuilder();

    // Copy all existing properties
    builder.subject(event.subject());
    builder.description(event.description());
    builder.startsAt(event.startsAt());
    builder.endsAt(event.endsAt());

    // Apply the change based on property type
    switch (property) {
      case SUBJECT:
        builder.subject(newValue);
        break;
      case START:
        LocalDateTime newStart = LocalDateTime.parse(newValue,
            java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
        builder.startsAt(newStart);
        break;
      case END:
        LocalDateTime newEnd = LocalDateTime.parse(newValue,
            java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
        builder.endsAt(newEnd);
        break;
      case DESCRIPTION:
        builder.description(newValue);
        break;
      case LOCATION:
        // Location needs to be added to Event class
        throw new UnsupportedOperationException("Location property not yet implemented in Event");
      case STATUS:
        // Status needs to be added to Event class
        throw new UnsupportedOperationException("Status property not yet implemented in Event");
    }

    return builder.build();
  }

  /**
  private IEvent createSeriesEndingBefore(IEvent originalSeries, LocalDateTime endBefore) {
    Event.EventBuilder builder = new Event.EventBuilder();

    builder.subject(originalSeries.subject());
    builder.description(originalSeries.description());
    builder.startsAt(originalSeries.startsAt());
    builder.endsAt(originalSeries.endsAt());
    builder.weekdays(new HashSet<>(originalSeries.weekdays()));

    // Calculate when to end this series (day before the split point)
    LocalDateTime splitPoint = endBefore.minusDays(1);
    builder.repeatUntil(splitPoint);

    return builder.build();
  }

  private IEvent createSeriesStartingFrom(IEvent originalSeries, LocalDateTime startFrom) {
    Event.EventBuilder builder = new Event.EventBuilder();

    builder.subject(originalSeries.subject());
    builder.description(originalSeries.description());

    // Adjust start and end times to the new starting date
    long daysDiff = java.time.temporal.ChronoUnit.DAYS.between(
        originalSeries.startsAt().toLocalDate(),
        startFrom.toLocalDate()
    );

    builder.startsAt(startFrom);
    builder.endsAt(originalSeries.endsAt().plusDays(daysDiff));
    builder.weekdays(new HashSet<>(originalSeries.weekdays()));

    // Keep the same end condition
    if (originalSeries.repeatUntil() != null) {
      builder.repeatUntil(originalSeries.repeatUntil());
    } else if (originalSeries.repetition() > 0) {
      // Adjust repetition count based on how many occurrences already passed
      // This is complex - for now, keep original repetition
      builder.repetition(originalSeries.repetition());
    }

    return builder.build();
  }
   **/
}
