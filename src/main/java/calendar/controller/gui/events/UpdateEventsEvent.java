package calendar.controller.gui.events;

import calendar.model.Event;
import java.util.List;

public class UpdateEventsEvent {
  public final List<Event> events;

  public UpdateEventsEvent(List<Event> events) {
    this.events = events;
  }
}
