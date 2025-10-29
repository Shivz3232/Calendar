package calendar.model;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;
import java.util.UUID;

public class EventV1 implements Event {
  private final UUID seriesId;
  private final String subject;
  private final String description;
  private final LocalDateTime startsAt;
  private final LocalDateTime endsAt;
  private final int hashCode;

  private EventV1(String subject, String description, LocalDateTime startsAt, LocalDateTime endsAt,
                  UUID seriesId) {
    this.seriesId = Objects.requireNonNull(seriesId);
    this.subject = Objects.requireNonNull(subject);
    this.description = description;
    this.startsAt = Objects.requireNonNull(startsAt);
    this.endsAt = Objects.requireNonNull(endsAt);
    this.hashCode = computeHashCode();

    if (endsAt.isBefore(startsAt)) {
      throw new IllegalArgumentException("end date must be before start date");
    }
  }

  @Override
  public UUID seriesId() {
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
    if (o == null) {
      return false;
    }

    if (this == o) {
      return true;
    }

    if (!(o instanceof Event)) {
      return false;
    }

    return ((Event) o).matches(this.subject, this.startsAt, this.endsAt);
  }

  private int computeHashCode() {
    return Objects.hash(this.startsAt.toLocalDate().atStartOfDay(ZoneId.systemDefault()));
  }

  public static class Builder {
    private UUID seriesId;
    private String subject;
    private String description;
    private LocalDateTime startsAt;
    private LocalDateTime endsAt;

    public Builder() {
      this.seriesId = null;
      this.subject = null;
      this.description = null;
      this.startsAt = null;
      this.endsAt = null;
    }

    public Builder(Event event) {
      this.subject = event.subject();
      this.description = event.description();
      this.startsAt = event.startsAt();
      this.endsAt = event.endsAt();
    }

    public Builder seriesId(UUID seriesId) {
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

    public Event build() {
      return new EventV1(this.subject, this.description, this.startsAt, this.endsAt,
          this.seriesId == null ? UUID.randomUUID() : this.seriesId);
    }
  }
}
