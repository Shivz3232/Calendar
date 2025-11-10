package calendar.controller.commands;

import calendar.controller.Command;
import calendar.model.Model;
import calendar.view.View;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.TimeZone;

public class CopyEventCommand implements Command {
  private final String subject;
  private final ZonedDateTime startsAt;
  private final String calendar;
  private final ZonedDateTime targetTimestamp;

  public CopyEventCommand(String subject, LocalDateTime startsAt, String calendar,
                          LocalDateTime targetTimestamp) {
    this.subject = Objects.requireNonNull(subject);
    this.startsAt = Objects.requireNonNull(startsAt).atZone(TimeZone.getDefault().toZoneId());
    this.calendar = Objects.requireNonNull(calendar);
    this.targetTimestamp =
        Objects.requireNonNull(targetTimestamp).atZone(TimeZone.getDefault().toZoneId());
  }

  @Override
  public void execute(Model model, View view) {
    model.copyEvent(subject, startsAt, calendar, targetTimestamp);
  }
}
