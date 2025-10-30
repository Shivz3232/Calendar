package calendar.model;

/**
 * Enum representing the mode of location.
 */
public enum Location {
  PHYSICAL,
  ONLINE;

  public static Location stringToLocation(String value) {
    switch (value) {
      case "physical":
        return PHYSICAL;
      case "online":
        return ONLINE;
      default:
        throw new IllegalArgumentException("Unknown location" );
    }
  }
}
