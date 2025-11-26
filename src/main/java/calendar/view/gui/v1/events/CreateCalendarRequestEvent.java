package calendar.view.gui.v1.events;

import java.time.ZoneId;

/**
 * Class for CreateCalendarRequestEvent.
 */
public class CreateCalendarRequestEvent {
  public final String name;
  public final ZoneId zoneId;

  /**
   * Constructor for CreateCalendarRequestEvent.
   *
   * @param name name
   * @param zoneId zoneId
   */
  public CreateCalendarRequestEvent(String name, ZoneId zoneId) {
    this.name = name;
    this.zoneId = zoneId;
  }
}
