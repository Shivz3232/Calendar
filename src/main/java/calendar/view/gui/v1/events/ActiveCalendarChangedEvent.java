package calendar.view.gui.v1.events;

/**
 * Class for ActiveCalendarChangedEvent.
 */
public class ActiveCalendarChangedEvent {
  public final String calendarName;

  /**
   * Constructor for ActiveCalendarChangedEvent.
   *
   * @param calendarName calendar name
   */
  public ActiveCalendarChangedEvent(String calendarName) {
    this.calendarName = calendarName;
  }
}
