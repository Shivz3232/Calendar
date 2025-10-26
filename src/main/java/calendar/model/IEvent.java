package calendar.model;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.HashSet;

public interface IEvent {
  String subject();
  String description();
  LocalDateTime startsAt();
  LocalDateTime endsAt();
  HashSet<DayOfWeek> weekdays();
  int repetition();
  LocalDateTime repeatUntil();
  IEvent copy();
  boolean matches(String subject, LocalDateTime startsAt, LocalDateTime endsAt);
}
