package calendar.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * This interface represents all the methods required to represent a calendar event.
 */
public interface Event {
  /**
   * This method returns the id of the series the event belongs to.
   *
   * @return A UUID of the belonging series.
   */
  UUID seriesId();

  /**
   * This method return the subject of the event.
   *
   * @return String subject.
   */
  String subject();

  /**
   * This method returns the description of the event.
   *
   * @return String description.
   */
  String description();

  /**
   * This method returns the start timestamp of the event.
   *
   * @return A LocalDateTime start timestamp.
   */
  LocalDateTime startsAt();

  /**
   * This method returns the end timestamp of the event.
   *
   * @return A LocalDateTime end timestamp.
   */
  LocalDateTime endsAt();

  /**
   * This method returns the location of the event.
   *
   * @return A Location.
   */
  Location location();

  /**
   * This method returns the status of the event.
   *
   * @return A Status.
   */
  Status status();


  /**
   * This method help to quickly compare if a set of subject, start and end timestamps match
   * the event.
   *
   * @param subject The String subject to be matched.
   * @param startsAt The LocalDateTime timestamp to be matched against the event start timestamp.
   * @param endsAt The LocalDateTime timestamp to be matched against the event end timestamp.
   * @return True if matches perfectly, false otherwise.
   */
  boolean matches(String subject, LocalDateTime startsAt, LocalDateTime endsAt);
}
