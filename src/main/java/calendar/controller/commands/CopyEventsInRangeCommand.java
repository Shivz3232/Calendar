package calendar.controller.commands;

import calendar.controller.Command;
import calendar.model.Model;
import calendar.view.View;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.TimeZone;

public class CopyEventsInRangeCommand implements Command {
  private final ZonedDateTime startsAt;
  private final ZonedDateTime endsAt;
  private final String calendar;
  private final LocalDate targetTimeStamp;

  public CopyEventsInRangeCommand(LocalDateTime startsAt, LocalDateTime endsAt, String calendar,
                                  LocalDate targetTimeStamp) {
    this.startsAt = Objects.requireNonNull(startsAt).atZone(TimeZone.getDefault().toZoneId());
    this.endsAt = Objects.requireNonNull(endsAt).atZone(TimeZone.getDefault().toZoneId());;
    this.calendar = calendar;
    this.targetTimeStamp = targetTimeStamp;
  }

  @Override
  public void execute(Model model, View view) {
    model.copyEvents(this.startsAt, this.endsAt, this.calendar, this.targetTimeStamp);
  }
}
