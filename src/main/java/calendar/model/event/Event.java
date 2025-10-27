package calendar.model.event;

import calendar.model.IEvent;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;

public class Event implements IEvent {
  private static int seriesCounter = 0;

  private final int seriesId;
  private final String subject;
  private final String description;
  private final LocalDateTime startsAt;
  private final LocalDateTime endsAt;
  private final int hashCode;

  private Event(String subject, String description, LocalDateTime startsAt, LocalDateTime endsAt,
                int seriesId) {
    if (endsAt.isBefore(startsAt)) {
      throw new IllegalArgumentException("end date must be before start date");
    }

    this.seriesId = seriesId;
    this.subject = Objects.requireNonNull(subject);
    this.description = description;
    this.startsAt = Objects.requireNonNull(startsAt);
    this.endsAt = Objects.requireNonNull(endsAt);
    this.hashCode = computeHashCode();
  }

  public static int getNewSeriesId() {
    return ++seriesCounter;
  }

  @Override
  public int seriesId() {
    return this.seriesId;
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
  public Builder copy() {
    return new Event.Builder(this);
  }

  @Override
  public boolean matches(String subject, LocalDateTime startsAt, LocalDateTime endsAt) {
    return this.subject.equals(subject) && this.startsAt.equals(startsAt) &&
        this.endsAt.equals(endsAt);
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
    return Objects.hash(this.startsAt.toLocalDate().atStartOfDay(ZoneId.systemDefault()));
  }

  public static class Builder {
    private int seriesId;
    private String subject;
    private String description;
    private LocalDateTime startsAt;
    private LocalDateTime endsAt;

    public Builder() {
      this.seriesId = -1;
      this.subject = null;
      this.description = null;
      this.startsAt = null;
      this.endsAt = null;
    }

    public Builder(Event event) {
      this.seriesId = -1;
      this.subject = event.subject();
      this.description = event.description();
      this.startsAt = event.startsAt();
      this.endsAt = event.endsAt();
    }

    public Builder seriesId(int seriesId) {
      this.seriesId = seriesId;
      return this;
    }

    public Builder subject(String subject) {
      this.subject = subject;
      return this;
    }

    public Builder description(String description) {
      this.description = description;
      return this;
    }

    public Builder startsAt(LocalDateTime startsAt) {
      this.startsAt = startsAt;
      return this;
    }

    public Builder endsAt(LocalDateTime endsAt) {
      this.endsAt = endsAt;
      return this;
    }

    public IEvent build() {
      return new Event(this.subject, this.description, this.startsAt, this.endsAt,
          this.seriesId == -1 ? getNewSeriesId() : this.seriesId);
    }
  }
}
