package calendar.controller.textual.commands;

import calendar.controller.textual.Command;
import calendar.model.Model;
import calendar.view.textual.View;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * This class represents the command to copy events in range.
 */
public class CopyEventsInRangeCommand implements Command {
  private final LocalDateTime startsAt;
  private final LocalDateTime endsAt;
  private final String calendar;
  private final LocalDate targetTimeStamp;

  /**
   * Creates a command to copy events in range to the specified calendar.
   *
   * @param startsAt start date time
   * @param endsAt end date time
   * @param calendar calendar name
   * @param targetTimeStamp new start date for copied events
   */
  public CopyEventsInRangeCommand(LocalDateTime startsAt, LocalDateTime endsAt, String calendar,
                                  LocalDate targetTimeStamp) {
    this.startsAt = Objects.requireNonNull(startsAt);
    this.endsAt = Objects.requireNonNull(endsAt);
    this.calendar = calendar;
    this.targetTimeStamp = targetTimeStamp;
  }

  @Override
  public void execute(Model model, View view) {
    model.copyEvents(this.startsAt, this.endsAt, this.calendar, this.targetTimeStamp);
  }
}
