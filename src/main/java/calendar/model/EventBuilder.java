package calendar.model;

import java.time.LocalDateTime;
import java.util.UUID;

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
  public EventBuilder startsAt(LocalDateTime startsAt);
  public LocalDateTime startsAt();

  /**
   * Set the end timestamp of the event to be built.
   *
   * @param endsAt End timestamp with LocalDateTime type.
   * @return Self.
   */
  public EventBuilder endsAt(LocalDateTime endsAt);
  public LocalDateTime endsAt();

  /**
   * Set the end timestamp of the event to be built.
   *
   * @param endsAt End timestamp with LocalDateTime type.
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
   * A method to construct an EventV1 object using the configured values.
   *
   * @return The EventV1 object.
   */
  public Event build();
}
