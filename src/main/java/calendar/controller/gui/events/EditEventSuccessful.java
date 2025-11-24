package calendar.controller.gui.events;

import calendar.model.Event;

public class EditEventSuccessful {
  public final Event updatedEvent;

  public EditEventSuccessful(Event updatedEvent) {
    this.updatedEvent = updatedEvent;
  }
}
