package calendar.view.gui.v1.events;

import calendar.model.Event;

public class EditEventEvent {
  public final Event originalEvent;
  public final Event updatedEvent;
  public final EditType editType;

  public EditEventEvent(Event originalEvent, Event updatedEvent, EditType editType) {
    this.originalEvent = originalEvent;
    this.updatedEvent = updatedEvent;
    this.editType = editType;
  }

  public enum EditType {
    SINGLE,
    FORWARD,
    SERIES
  }
}
