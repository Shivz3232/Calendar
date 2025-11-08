package calendar.controller.commands;

import calendar.controller.Command;
import calendar.model.Model;
import calendar.view.View;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class CopyEventsInRangeCommand implements Command {
  private final LocalDateTime startsAt;
  private final LocalDateTime endsAt;
  private final String calendar;
  private final LocalDate to;

  public CopyEventsInRangeCommand(LocalDateTime startsAt, LocalDateTime endsAt, String calendar,
                                  LocalDate localDate) {
    this.startsAt = startsAt;
    this.endsAt = endsAt;
    this.calendar = calendar;
    to = localDate;
  }

  @Override
  public void execute(Model model, View view) {

  }
}
