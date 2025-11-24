package calendar.view.gui.v1.events;

import calendar.model.Event;

/**
 * This class represents the high level event of saving the details of a modified calendar event.
 */
public class EditEventEvent {
  public final Event originalEvent;
  public final Event updatedEvent;
  public final EditType editType;

  /**
   * Initializes the event with th required parameters.
   *
   * @param originalEvent The event that is being modified.
   * @param updatedEvent The event containing the modified details.
   * @param editType Scope of the edit.
   */
  public EditEventEvent(Event originalEvent, Event updatedEvent, EditType editType) {
    this.originalEvent = originalEvent;
    this.updatedEvent = updatedEvent;
    this.editType = editType;
  }

  /**
   * Scope of the edit event.
   *
   * <p>SINGLE: Edit only that event.
   * FORWARD: Edit the select and all related future events.
   * SERIES: Edit all the events belonging to this event's series.
   */
  public enum EditType {
    SINGLE,
    FORWARD,
    SERIES
  }
}
