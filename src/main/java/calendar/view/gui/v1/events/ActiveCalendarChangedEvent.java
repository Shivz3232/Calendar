package calendar.view.gui.v1.events;

public class ActiveCalendarChangedEvent {
  public final String calendarName;

  public ActiveCalendarChangedEvent(String calendarName) {
    this.calendarName = calendarName;
  }
}
