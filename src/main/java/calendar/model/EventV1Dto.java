package calendar.model;

import java.time.DayOfWeek;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.UUID;

/**
 * This class represents a dumb Data Transfer Object (DTO) for a calendar event.
 */
public class EventV1Dto implements Event {
  private final String subject;
  private final String description;
  private final HashSet<DayOfWeek> weekdays;
  private final ZonedDateTime startsAt;
  private final ZonedDateTime endsAt;
  private final Location location;
  private final Status status;

  private EventV1Dto(String subject, String description, ZonedDateTime startsAt,
                     ZonedDateTime endsAt,
                     Location location, Status status, HashSet<DayOfWeek> weekdays) {
    this.subject = subject;
    this.description = description;
    this.startsAt = startsAt;
    this.endsAt = endsAt;
    this.location = location;
    this.status = status;
    this.weekdays = weekdays;
  }

  @Override
  public UUID seriesId() {
    return null;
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
    throw new UnsupportedOperationException("Can't check similarity with a DTO");
  }

  /**
   * This class helps build a customized version of the event DTO.
   */
  public static class Builder implements EventBuilder {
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

    @Override
    public EventBuilder seriesId(UUID seriesId) {
      throw new UnsupportedOperationException("Can't set Series ID on DTO");
    }

    @Override
    public EventBuilder subject(String subject) {
      this.subject = subject;
      return this;
    }

    @Override
    public EventBuilder description(String description) {
      this.description = description;
      return this;
    }

    @Override
    public EventBuilder startsAt(ZonedDateTime startsAt) {
      this.startsAt = startsAt;
      return this;
    }

    @Override
    public ZonedDateTime startsAt() {
      return this.startsAt;
    }

    @Override
    public EventBuilder endsAt(ZonedDateTime endsAt) {
      this.endsAt = endsAt;
      return this;
    }

    @Override
    public ZonedDateTime endsAt() {
      return this.endsAt;
    }

    @Override
    public EventBuilder location(Location location) {
      this.location = location;
      return this;
    }

    @Override
    public EventBuilder status(Status status) {
      this.status = status;
      return this;
    }

    @Override
    public EventBuilder weekdays(HashSet<DayOfWeek> weekdays) {
      this.weekdays = weekdays;
      return this;
    }

    @Override
    public Event build() {
      return new EventV1Dto(this.subject, this.description, this.startsAt, this.endsAt,
          this.location,
          this.status, this.weekdays);
    }
  }
}
