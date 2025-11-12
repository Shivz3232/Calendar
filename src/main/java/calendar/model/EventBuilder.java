package calendar.model;

import java.time.DayOfWeek;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.UUID;

/**
 * The interface of Event Builder.
 */
public interface EventBuilder {
  /**
   * Set the series of the event to be built.
   *
   * @param seriesId UUID of the series the event could belong to.
   * @return Self.
   */
  public EventBuilder seriesId(UUID seriesId);

  /**
   * Set the subject of the event to be built.
   *
   * @param subject Subject with String type.
   * @return Self.
   */
  public EventBuilder subject(String subject);

  /**
   * Set the description of the event to be built.
   *
   * @param description Description with String type.
   * @return Self.
   */
  public EventBuilder description(String description);

  /**
   * Set the start timestamp of the event to be built.
   *
   * @param startsAt Start timestamp with LocalDateTime type.
   * @return Self.
   */
  public EventBuilder startsAt(ZonedDateTime startsAt);

  /**
   * Returns the startsat set in the builder.
   *
   * @return timestamp of startsat
   */
  public ZonedDateTime startsAt();

  /**
   * Set the end timestamp of the event to be built.
   *
   * @param endsAt End timestamp with LocalDateTime type.
   * @return Self.
   */
  public EventBuilder endsAt(ZonedDateTime endsAt);

  /**
   * Returns the endsat set in the builder.
   *
   * @return timestamp of endsat
   */
  public ZonedDateTime endsAt();

  /**
   * Set the end timestamp of the event to be built.
   *
   * @param location Location of the event.
   * @return Self.
   */
  public EventBuilder location(Location location);

  /**
   * Set the status of the event to be built.
   *
   * @param status status with ShowStatus type.
   * @return Self.
   */
  public EventBuilder status(Status status);

  /**
   * Used to set the days the event repeats on.
   *
   * @param weekdays the days the event occurs on
   * @return self
   */
  public EventBuilder weekdays(HashSet<DayOfWeek> weekdays);

  /**
   * A method to construct an EventV1 object using the configured values.
   *
   * @return The EventV1 object.
   */
  public Event build();
}
