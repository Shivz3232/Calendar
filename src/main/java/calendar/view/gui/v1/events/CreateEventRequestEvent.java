package calendar.view.gui.v1.events;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.HashSet;

/**
 * Event published by the GUI when the user requests creation of a new event.
 * Supports both single and recurring events.
 */
public class CreateEventRequestEvent {
  public final String subject;
  public final String description; // may be null
  public final ZonedDateTime startsAt;
  public final ZonedDateTime endsAt;

  public final boolean recurring;
  public final HashSet<DayOfWeek> weekdays; // may be empty if non-recurring
  public final Integer repetition;          // if non-null -> "For N times"
  public final LocalDate repeatUntil;       // if non-null -> "Until date"

  /**
   * Method to CreateEventRequestEvent.
   *
   * @param subject subject
   * @param description description
   * @param startsAt starts at
   * @param endsAt ends at
   * @param recurring true if  yes, false otherwise
   * @param weekdays HashSet of weekdays
   * @param repetition no of times events repeating
   * @param repeatUntil repeat until date
   */
  public CreateEventRequestEvent(String subject,
                                 String description,
                                 ZonedDateTime startsAt,
                                 ZonedDateTime endsAt,
                                 boolean recurring,
                                 HashSet<DayOfWeek> weekdays,
                                 Integer repetition,
                                 LocalDate repeatUntil) {
    this.subject = subject;
    this.description = description;
    this.startsAt = startsAt;
    this.endsAt = endsAt;
    this.recurring = recurring;
    this.weekdays = weekdays;
    this.repetition = repetition;
    this.repeatUntil = repeatUntil;
  }
}
