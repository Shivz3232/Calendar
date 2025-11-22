package calendar.controller.gui;

public enum Action {
  PREVIOUS_MONTH("previous_month"),
  NEXT_MONTH("next_month"),

  CREATE_CALENDAR("create_calendar"),
  SWITCH_CALENDAR("switch_calendar"),;

  private final String value;

  Action(String value) {
    this.value = value;
  }

  public String getValue() {
    return value;
  }

  @Override
  public String toString() {
    return value;
  }

  public static Action fromString(String value) {
    for (Action a : Action.values()) {
      if (a.value.equalsIgnoreCase(value)) {
        return a;
      }
    }
    throw new IllegalArgumentException("Unknown Action: " + value);
  }
}
