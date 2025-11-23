package calendar.view.gui.v1.events;

import java.time.ZoneId;

public class CreateCalendarRequestEvent {
  public final String name;
  public final ZoneId zoneId;

  public CreateCalendarRequestEvent(String name, ZoneId zoneId) {
    this.name = name;
    this.zoneId = zoneId;
  }
}
