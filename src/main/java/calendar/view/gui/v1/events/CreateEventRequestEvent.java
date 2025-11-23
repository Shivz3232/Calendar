package calendar.view.gui.v1.events;

import java.time.ZonedDateTime;

public class CreateEventRequestEvent {
  public final String subject;
  public final ZonedDateTime startsAt;
  public final ZonedDateTime endsAt;

  public CreateEventRequestEvent(String subject, ZonedDateTime startsAt, ZonedDateTime endsAt) {
    this.subject = subject;
    this.startsAt = startsAt;
    this.endsAt = endsAt;
  }
}
