package calendar.model;

/**
 * Enum representing the status of event.
 */
public enum Status {
  PUBLIC,
  PRIVATE;

  public static Status stringToStatus (String value){
    switch (value){
      case "public":
        return PUBLIC;
      case "private":
        return PRIVATE;
      default:
        throw new IllegalArgumentException("Unknown status");
    }
  }
}
