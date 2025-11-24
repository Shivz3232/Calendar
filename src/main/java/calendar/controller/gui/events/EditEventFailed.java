package calendar.controller.gui.events;

import java.util.Objects;

/**
 * This class represents the event pushed by the controller to notify view(s) of failure while
 * trying to edit and event.
 */
public class EditEventFailed {
  public final String message;

  /**
   * A simple constructor setting the required fields.
   *
   * @param message A String indicating the reason for failure.
   */
  public EditEventFailed(String message) {
    this.message = Objects.requireNonNull(message);
  }
}
