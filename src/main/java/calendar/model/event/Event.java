package calendar.model.event;

import calendar.model.IEvent;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Objects;

public class Event implements IEvent {
  private final String subject;
  private final String description;
  private final LocalDateTime startsAt;
  private final LocalDateTime endsAt;
  private final HashSet<DayOfWeek> weekdays;
  private final int repetition;
  private final LocalDateTime repeatUntil;
  private final int hashCode;

  private Event(String subject, String description, LocalDateTime startsAt, LocalDateTime endsAt, HashSet<DayOfWeek> weekdays, int repetition, LocalDateTime repeatUntil) {
    this.subject = Objects.requireNonNull(subject);
    this.description = description;
    this.startsAt = Objects.requireNonNull(startsAt);
    this.endsAt = Objects.requireNonNull(endsAt);
    this.weekdays = Objects.requireNonNull(weekdays);
    this.repetition = repetition;
    this.repeatUntil = repeatUntil;
    this.hashCode = computeHashCode();

    validateParams();
  }

  private void validateParams() {
    if (endsAt.isBefore(startsAt)) {
      throw new IllegalArgumentException("end date must be before start date");
    }

    if (!weekdays.isEmpty()) {
      if (repetition == 0 && repeatUntil == null) {
        throw new IllegalArgumentException("Malformed create event series command");
      }

      if (repetition == 0 && repeatUntil.isBefore(this.endsAt)) {
        throw new IllegalArgumentException("Repetition cannot be less than end date");
      } else if (repetition < 0) {
        throw new IllegalArgumentException("Invalid repetition");
      }
    }
  }

  @Override
  public String subject() {
    return this.subject;
  }

  @Override
  public String description() {
    return this.description;
  }

  @Override
  public LocalDateTime startsAt() {
    return this.startsAt;
  }

  @Override
  public LocalDateTime endsAt() {
    return this.endsAt;
  }

  @Override
  public HashSet<DayOfWeek> weekdays() {
    return this.weekdays;
  }

  @Override
  public int repetition() {
    return this.repetition;
  }

  @Override
  public LocalDateTime repeatUntil() {
    return this.repeatUntil;
  }

  @Override
  public Event copy() {
    return new Event(
        this.subject,
        this.description,
        this.startsAt,
        this.endsAt,
        new HashSet<>(this.weekdays),
        this.repetition,
        this.repeatUntil
    );
  }

  @Override
  public boolean matches(String subject, LocalDateTime startsAt, LocalDateTime endsAt) {
    return this.subject.equals(subject)
        && this.startsAt.equals(startsAt)
        && this.endsAt.equals(endsAt);
  }

  @Override
  public int hashCode() {
    return this.hashCode;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }

    if (!(o instanceof IEvent)) {
      return false;
    }

    return ((IEvent) o).matches(this.subject, this.startsAt, this.endsAt);
  }

  private int computeHashCode() {
    return Objects.hash(
        this.startsAt.toLocalDate().atStartOfDay(ZoneId.systemDefault())
    );
  }

  public static class EventBuilder {
    private String subject;
    private String description;
    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
    private HashSet<DayOfWeek> weekdays;
    private int repetition;
    private LocalDateTime repeatUntil;

    public EventBuilder() {
      this.subject = null;
      this.description = null;
      this.startsAt = null;
      this.endsAt = null;
      this.weekdays = new HashSet<>();
      this.repetition = 0;
      this.repeatUntil = null;
    }

    public void subject(String subject) {
      this.subject = subject;
    }

    public void description(String description) { this.description = description; }

    public void startsAt(LocalDateTime startsAt) {
      this.startsAt = startsAt;
    }

    public void endsAt(LocalDateTime endsAt) {
      this.endsAt = endsAt;
    }

    public void weekdays(HashSet<DayOfWeek> weekdays) {
      this.weekdays = weekdays;
    }

    public void repetition(int repetition) {
      this.repetition = repetition;
    }

    public void repeatUntil(LocalDateTime repeatUntil) {
      this.repeatUntil = Objects.requireNonNull(repeatUntil);
    }

    public IEvent build() {
      return new Event(
          this.subject,
          this.description,
          this.startsAt,
          this.endsAt,
          this.weekdays,
          this.repetition,
          this.repeatUntil
      );
    }
  }
}
