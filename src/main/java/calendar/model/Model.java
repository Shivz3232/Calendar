package calendar.model;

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

public class Model implements IModel {
  private final IRepository repository;

  public Model() {
    repository = new Repository();
  }

  @Override
  public void createEvent(IEvent event) {
    if (repository.exists(event)) {
      throw new IllegalArgumentException("Event already exists");
    }

    repository.insert(event);
  }

  @Override
  public void createEventSeries(IEvent event, HashSet<DayOfWeek> weekdays, int repetition) {
    if (!event.startsAt().toLocalDate().isEqual(event.endsAt().toLocalDate())) {
      throw new IllegalArgumentException("Event in a series cannot span more than 24 hours");
    }

    if (weekdays.isEmpty()) {
      throw new IllegalArgumentException("Weekdays cannot be empty");
    }

    if (repetition <= 0) {
      throw new IllegalArgumentException("Invalid repetition");
    }

    List<DayOfWeek> sortedWeekDays = new ArrayList<>(weekdays);
    sortedWeekDays.sort(Comparator.comparingInt(DayOfWeek::getValue));

    int daysToAdvance;
    DayOfWeek closestFutureDayOfWeek = getClosestFutureDayOfWeek(event.startsAt().getDayOfWeek(), sortedWeekDays);
    if (closestFutureDayOfWeek.getValue() < event.startsAt().getDayOfWeek().getValue()) {
      daysToAdvance = 7 - (event.startsAt().getDayOfWeek().getValue() - closestFutureDayOfWeek.getValue());
    } else if (closestFutureDayOfWeek == event.startsAt().getDayOfWeek()) {
      daysToAdvance = 0;
    } else {
      daysToAdvance = closestFutureDayOfWeek.getValue() - event.startsAt().getDayOfWeek().getValue();
    }

    int count = 0;
    int marker = sortedWeekDays.indexOf(closestFutureDayOfWeek);
    LocalDateTime startsAt = event.startsAt().plusDays(daysToAdvance);
    LocalDateTime endsAt = event.endsAt().plusDays(daysToAdvance);

    List<IEvent> eventsToBeInserted = new ArrayList<>();
    Event.EventBuilder builder = new Event.EventBuilder();
    builder.subject(event.subject());
    builder.description(event.description());
    for (; count < repetition; count++) {
      for (IEvent e: repository) {
        if (Objects.equals(e.subject(), event.subject()) && e.startsAt().equals(startsAt) && e.endsAt().equals(endsAt)) {
          throw new IllegalArgumentException("Event series clashes with another event");
        }
      }

      builder.startsAt(startsAt);
      builder.endsAt(endsAt);
      eventsToBeInserted.add(builder.build());

      int nextMarker = (marker + 1) % sortedWeekDays.size();

      if (nextMarker < marker) {
        daysToAdvance = 7 - (sortedWeekDays.get(marker).getValue() - sortedWeekDays.get(nextMarker).getValue());
      } else if (nextMarker == marker) {
        daysToAdvance = 7;
      } else {
        daysToAdvance = sortedWeekDays.get(nextMarker).getValue() - sortedWeekDays.get(marker).getValue();
      }

      marker = nextMarker;
      startsAt = startsAt.plusDays(daysToAdvance);
      endsAt = endsAt.plusDays(daysToAdvance);
    }

    for (IEvent e: eventsToBeInserted) {
      repository.insert(e);
    }
  }

  @Override
  public void createEventSeries(IEvent event, HashSet<DayOfWeek> weekdays, LocalDate repeatUntil) {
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
    DayOfWeek closestFutureDayOfWeek = getClosestFutureDayOfWeek(event.startsAt().getDayOfWeek(), sortedWeekDays);
    if (closestFutureDayOfWeek.getValue() < event.startsAt().getDayOfWeek().getValue()) {
      daysToAdvance = 7 - (event.startsAt().getDayOfWeek().getValue() - closestFutureDayOfWeek.getValue());
    } else if (closestFutureDayOfWeek == event.startsAt().getDayOfWeek()) {
      daysToAdvance = 0;
    } else {
      daysToAdvance = closestFutureDayOfWeek.getValue() - event.startsAt().getDayOfWeek().getValue();
    }

    int marker = sortedWeekDays.indexOf(closestFutureDayOfWeek);
    LocalDateTime startsAt = event.startsAt().plusDays(daysToAdvance);
    LocalDateTime endsAt = event.endsAt().plusDays(daysToAdvance);

    List<IEvent> eventsToBeInserted = new ArrayList<>();
    Event.EventBuilder builder = new Event.EventBuilder();
    builder.subject(event.subject());
    builder.description(event.description());
    while (repeatUntil.isEqual(endsAt.toLocalDate()) || repeatUntil.isAfter(endsAt.toLocalDate())) {
      for (IEvent e: repository) {
        if (Objects.equals(e.subject(), event.subject()) && e.startsAt().equals(startsAt) && e.endsAt().equals(endsAt)) {
          throw new IllegalArgumentException("Event series clashes with another event");
        }
      }

      builder.startsAt(startsAt);
      builder.endsAt(endsAt);
      eventsToBeInserted.add(builder.build());

      int nextMarker = (marker + 1) % sortedWeekDays.size();

      if (nextMarker < marker) {
        daysToAdvance = 7 - (sortedWeekDays.get(marker).getValue() - sortedWeekDays.get(nextMarker).getValue());
      } else if (nextMarker == marker) {
        daysToAdvance = 7;
      } else {
        daysToAdvance = sortedWeekDays.get(nextMarker).getValue() - sortedWeekDays.get(marker).getValue();
      }

      marker = nextMarker;
      startsAt = startsAt.plusDays(daysToAdvance);
      endsAt = endsAt.plusDays(daysToAdvance);
    }

    for (IEvent e: eventsToBeInserted) {
      repository.insert(e);
    }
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
}
