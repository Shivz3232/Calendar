package calendar.controller.gui.events;

import calendar.model.Event;
import java.util.List;
import java.util.Objects;

/**
 * This class represents the event pushed by the controller to notify the view(s) of updating their
 * set of events.
 */
public class UpdateEventsInMonth {
  public final List<Event> events;

  /**
   * A simple constructor setting the required fields.
   *
   * @param events A list of events the view(s) must refresh itself with.
   */
  public UpdateEventsInMonth(List<Event> events) {
    this.events = Objects.requireNonNull(events);
  }
}
