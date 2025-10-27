package calendar.model;

import calendar.controller.commands.EditProperty;
import calendar.model.event.Event;
import calendar.model.util.SeriesDatesGenerator;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class Model implements IModel {
  private final IRepository repository;

  public Model() {
    repository = new Repository();
  }

  @Override
  public void createEvent(Consumer<Event.Builder> consumer) {
    Event.Builder builder = new Event.Builder();
    consumer.accept(builder);
    IEvent event = builder.build();
    validateEvent(event);

    if (repository.exists(event)) {
      throw new IllegalArgumentException("Event already exists");
    }

    repository.insert(event);
  }

  @Override
  public void createEventSeries(Consumer<Event.Builder> consumer, HashSet<DayOfWeek> weekdays,
                                int repetition) {
    if (weekdays == null || weekdays.isEmpty()) {
      throw new IllegalArgumentException("Weekdays cannot be null or empty");
    }

    if (repetition <= 0) {
      throw new IllegalArgumentException("Invalid repetition");
    }

    Event.Builder eventBuilder = new Event.Builder();
    consumer.accept(eventBuilder);
    IEvent baseEvent = eventBuilder.build();
    validateEvent(baseEvent);

    if (!baseEvent.startsAt().toLocalDate().isEqual(baseEvent.endsAt().toLocalDate())) {
      throw new IllegalArgumentException("Event in a series cannot span more than 24 hours");
    }

    List<List<LocalDateTime>> seriesDates =
        SeriesDatesGenerator.generate(baseEvent.startsAt(), baseEvent.endsAt(), weekdays,
            repetition);

    List<IEvent> eventsToBeInserted =
        generateEventsWithSeriesDates(UUID.randomUUID(), eventBuilder, seriesDates);

    repository.insertAll(eventsToBeInserted);
  }

  @Override
  public void createEventSeries(Consumer<Event.Builder> consumer, HashSet<DayOfWeek> weekdays,
                                LocalDate repeatUntil) {
    if (weekdays == null || weekdays.isEmpty()) {
      throw new IllegalArgumentException("Weekdays cannot be null or empty");
    }

    if (repeatUntil == null) {
      throw new IllegalArgumentException("RepeatUntil cannot be null");
    }

    Event.Builder eventBuilder = new Event.Builder();
    consumer.accept(eventBuilder);
    IEvent baseEvent = eventBuilder.build();
    validateEvent(baseEvent);

    if (!baseEvent.startsAt().toLocalDate().isEqual(baseEvent.endsAt().toLocalDate())) {
      throw new IllegalArgumentException("Event in a series cannot span more than 24 hours");
    }

    if (repeatUntil.equals(baseEvent.endsAt().toLocalDate()) ||
        repeatUntil.isBefore(baseEvent.endsAt().toLocalDate())) {
      throw new IllegalArgumentException("RepeatUntil has to be after endsAt");
    }

    List<List<LocalDateTime>> seriesDates =
        SeriesDatesGenerator.generate(baseEvent.startsAt(), baseEvent.endsAt(), weekdays,
            repeatUntil);

    List<IEvent> eventsToBeInserted =
        generateEventsWithSeriesDates(UUID.randomUUID(), eventBuilder, seriesDates);

    repository.insertAll(eventsToBeInserted);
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

  private List<IEvent> generateEventsWithSeriesDates(UUID seriesId, Event.Builder builder,
                                                     List<List<LocalDateTime>> seriesDates) {
    List<IEvent> events = new ArrayList<>();

    for (List<LocalDateTime> dateList : seriesDates) {
      IEvent newEvent =
          builder.seriesId(seriesId).startsAt(dateList.get(0)).endsAt(dateList.get(1)).build();
      if (repository.exists(newEvent)) {
        throw new IllegalArgumentException(
            "Series clashes with another event on " + dateList.get(0) + " - " + dateList.get(1));
      }
      events.add(newEvent);
    }

    return events;
  }

  private void validateEvent(IEvent event) {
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
    Event.Builder builder = new Event.Builder();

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
