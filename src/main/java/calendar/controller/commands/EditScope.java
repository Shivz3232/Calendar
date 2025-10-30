package calendar.controller.commands;

/**
 * Enum representing the scope of an edit operation.
 */
public enum EditScope {
  /** Edit only a single event instance */
  SINGLE,

  /** Edit this event and all future events in the series */
  FORWARD,

  /** Edit all events in the series */
  SERIES
}