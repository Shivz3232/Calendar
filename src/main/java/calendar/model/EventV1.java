package calendar.model;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.UUID;

/**
 * This class represents an event stored by the first version of the calendar.
 */
public class EventV1 implements Event {
  private final int maxSubjectLength = 100;
  private final int maxDescriptionLength = 400;

  private final UUID seriesId;
  private final String subject;
  private final String description;
  private final HashSet<DayOfWeek> weekdays;
  private final ZonedDateTime startsAt;
  private final ZonedDateTime endsAt;
  private final Location location;
  private final Status status;
  private final int hashCode;

  /**
   * Initializes an event with the given parameters.
   *
   * @param subject String event subject.
   * @param description String event description.
   * @param startsAt ZonedDateTime of the event start timestamp.
   * @param endsAt ZonedDateTime of the event end timestamp.
   * @param location location of event.
   * @param status status of event.
   * @param seriesId ID of the series this event belongs to.
   */
  private EventV1(String subject, String description, ZonedDateTime startsAt, ZonedDateTime endsAt,
                  Location location, Status status, UUID seriesId, HashSet<DayOfWeek> weekdays) {
    this.seriesId = Objects.requireNonNull(seriesId);
    this.subject = Objects.requireNonNull(subject);
    this.description = description;
    this.startsAt = Objects.requireNonNull(startsAt);
    this.endsAt = Objects.requireNonNull(endsAt);
    this.location = location;
    this.status = status;
    this.hashCode = computeHashCode();
    this.weekdays = Objects.requireNonNull(weekdays);

    validate();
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
  public ZonedDateTime startsAt() {
    return this.startsAt;
  }

  @Override
  public ZonedDateTime endsAt() {
    return this.endsAt;
  }

  @Override
  public Location location() {
    return this.location;
  }

  @Override
  public Status status() {
    return this.status;
  }

  @Override
  public HashSet<DayOfWeek> weekdays() {
    return this.weekdays;
  }

  @Override
  public boolean matches(String subject, ZonedDateTime startsAt, ZonedDateTime endsAt) {
    return this.subject.equals(subject) && this.startsAt.isEqual(startsAt)
        && this.endsAt.isEqual(endsAt);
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
    return Objects.hash(this.startsAt.toLocalDate().atStartOfDay(this.startsAt.getZone()));
  }

  private void validate() {
    if (this.subject.length() > maxSubjectLength) {
      throw new IllegalArgumentException("Subject can't be longer than " + maxSubjectLength + " characters");
    }

    if  (this.description != null && this.description.length() > maxDescriptionLength) {
      throw new IllegalArgumentException("Description can't be longer than " + maxDescriptionLength + " characters");
    }

    if (endsAt.isBefore(startsAt)) {
      throw new IllegalArgumentException("end date must be before start date");
    }
  }

  /**
   * This class helps build a customized version of the event.
   */
  public static class Builder implements EventBuilder {
    private UUID seriesId;
    private String subject;
    private String description;
    private HashSet<DayOfWeek> weekdays;
    private ZonedDateTime startsAt;
    private ZonedDateTime endsAt;
    private Location location;
    private Status status;

    /**
     * Initializes the builder with all null values.
     */
    public Builder() {
      this.seriesId = null;
      this.subject = null;
      this.description = null;
      this.startsAt = null;
      this.endsAt = null;
      this.location = null;
      this.status = null;
      this.weekdays = new HashSet<>();
    }

    /**
     * Initializes the builder with starting values that of another event.
     * Note: It doesn't copy the series ID.
     *
     * @param event Target event to copy the starting values from.
     */
    public Builder(Event event) {
      this.subject = event.subject();
      this.description = event.description();
      this.startsAt = event.startsAt();
      this.endsAt = event.endsAt();
      this.location = event.location();
      this.status = event.status();
      this.weekdays = event.weekdays();
    }

    /**
     * This constructor helps in starting from a EventDto object.
     *
     * @param dto The DTO object from which the info should be copied.
     */
    public Builder(EventV1Dto dto) {
      this.subject = dto.subject();
      this.description = dto.description();
      this.startsAt = dto.startsAt();
      this.endsAt = dto.endsAt();
      this.location = dto.location();
      this.status = dto.status();
      this.weekdays = dto.weekdays();
    }

    @Override
    public Builder seriesId(UUID seriesId) {
      this.seriesId = seriesId;
      return this;
    }

    @Override
    public Builder subject(String subject) {
      this.subject = subject;
      return this;
    }

    @Override
    public Builder description(String description) {
      this.description = description;
      return this;
    }

    @Override
    public Builder startsAt(ZonedDateTime startsAt) {
      this.startsAt = startsAt;
      return this;
    }

    @Override
    public ZonedDateTime startsAt() {
      return this.startsAt;
    }

    @Override
    public Builder endsAt(ZonedDateTime endsAt) {
      this.endsAt = endsAt;
      return this;
    }

    @Override
    public ZonedDateTime endsAt() {
      return this.endsAt;
    }

    @Override
    public Builder location(Location location) {
      this.location = location;
      return this;
    }

    @Override
    public Builder status(Status status) {
      this.status = status;
      return this;
    }

    @Override
    public Builder weekdays(HashSet<DayOfWeek> weekdays) {
      this.weekdays = weekdays;
      return this;
    }

    @Override
    public Event build() {
      return new EventV1(this.subject, this.description, this.startsAt, this.endsAt, this.location,
          this.status, this.seriesId == null ? UUID.randomUUID() : this.seriesId, this.weekdays);
    }
  }
}
