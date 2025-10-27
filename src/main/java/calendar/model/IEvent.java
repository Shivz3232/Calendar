package calendar.model;

import calendar.model.event.Event;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.UUID;

public interface IEvent {
  UUID seriesId();
  String subject();
  String description();
  LocalDateTime startsAt();
  LocalDateTime endsAt();
  Event.Builder copy();
  boolean matches(String subject, LocalDateTime startsAt, LocalDateTime endsAt);
}
