package calendar.controller.textual.commands;

import calendar.controller.textual.Command;
import calendar.model.Model;
import calendar.view.textual.View;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.TimeZone;

/**
 * This class represents the command used to create a single event by the controller.
 */
public class CreateEventCommand implements Command {
  private final String subject;
  private final ZonedDateTime startsAt;
  private final ZonedDateTime endsAt;

  /**
   * Event subject, start timestamp and end timestamp are required to initialize this command.
   *
   * @param subject The subject of the event to be created.
   * @param startsAt The start timestamp of the event to be created.
   * @param endsAt The end timestamp of the event to be created.
   */
  public CreateEventCommand(String subject, LocalDateTime startsAt, LocalDateTime endsAt) {
    this.subject = subject;
    this.startsAt = Objects.requireNonNull(startsAt).atZone(TimeZone.getDefault().toZoneId());
    this.endsAt = Objects.requireNonNull(endsAt).atZone(TimeZone.getDefault().toZoneId());
  }

  @Override
  public void execute(Model model, View view) {
    model.createEvent(builder -> {
      builder.subject(subject).startsAt(startsAt).endsAt(endsAt);
    });
  }
}
