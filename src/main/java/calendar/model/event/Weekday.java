package calendar.model.event;

public enum Weekday {
  SUNDAY, MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY;

  public static Weekday fromChar(char c) {
    switch (Character.toUpperCase(c)) {
      case 'U': return SUNDAY;
      case 'M': return MONDAY;
      case 'T': return TUESDAY;
      case 'W': return WEDNESDAY;
      case 'R': return THURSDAY;
      case 'F': return FRIDAY;
      case 'S': return SATURDAY;
      default: throw new IllegalArgumentException("Invalid weekday code: " + c);
    }
  }
}
