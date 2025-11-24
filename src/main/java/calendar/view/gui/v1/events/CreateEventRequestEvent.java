package calendar.view.gui.v1.events;

import java.time.ZonedDateTime;

/**
 * Event published by the GUI when the user requests creation of a new event.
 */
public class CreateEventRequestEvent {
  public final String subject;
  public final String description; // optional, may be null
  public final ZonedDateTime startsAt;
  public final ZonedDateTime endsAt;

  public CreateEventRequestEvent(String subject, String description,
                                 ZonedDateTime startsAt, ZonedDateTime endsAt) {
    this.subject = subject;
    this.description = description;
    this.startsAt = startsAt;
    this.endsAt = endsAt;
  }
}
