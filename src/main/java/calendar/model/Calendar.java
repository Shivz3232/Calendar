package calendar.model;

import java.util.TimeZone;

public interface Calendar extends Repository {
  TimeZone getTimeZone();
}
