package calendar.model;

import java.util.TimeZone;

/**
 * This interface represents all methods required to represent a calendar.
 */
public interface Calendar extends Repository {

  /**
   * A method returning the time zone of a calendar.
   *
   * @return timezone of calendar
   */
  TimeZone getTimeZone();
}
