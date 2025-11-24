package calendar.controller.gui.events;

import calendar.model.Event;

/**
 * This class represents the event pushed by the controller to notify view(s) of success while
 * editing an event.
 */
public class EditEventSuccessful {
  public final Event updatedEvent;

  /**
   * A simple constructor setting the required fields.
   *
   * @param updatedEvent A calendar event with all the updated info.
   */
  public EditEventSuccessful(Event updatedEvent) {
    this.updatedEvent = updatedEvent;
  }
}
