package calendar.controller.gui.events;

import calendar.model.Event;
import java.util.List;
import java.util.Objects;

public class UpdateEventsEvent {
  public final List<Event> events;

  public UpdateEventsEvent(List<Event> events) {
    this.events = Objects.requireNonNull(events);
  }
}
