package calendar.model;

import calendar.model.event.Weekday;
import java.time.LocalDateTime;
import java.util.HashSet;

public interface IEvent {
  String subject();
  String description();
  LocalDateTime startsAt();
  LocalDateTime endsAt();
  HashSet<Weekday> weekdays();
  int repetition();
  LocalDateTime repeatUntil();
  IEvent copy();
  boolean matches(String subject, LocalDateTime startsAt, LocalDateTime endsAt);
}
