package calendar.model;

import java.time.LocalDateTime;
import java.util.UUID;

public interface Event {
  UUID seriesId();

  String subject();

  String description();

  LocalDateTime startsAt();

  LocalDateTime endsAt();

  boolean matches(String subject, LocalDateTime startsAt, LocalDateTime endsAt);
}
