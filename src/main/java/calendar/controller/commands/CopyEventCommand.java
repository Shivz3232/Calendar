package calendar.controller.commands;

import calendar.controller.Command;
import calendar.model.Model;
import calendar.view.View;
import java.time.LocalDateTime;
import java.util.Objects;

public class CopyEventCommand implements Command {
  private final String eventName;
  private final LocalDateTime startsAt;
  private final String calendar;
  private final LocalDateTime targetTimestamp;

  public CopyEventCommand(String eventName, LocalDateTime startsAt, String calendar,
                          LocalDateTime targetTimestamp) {
    this.eventName = Objects.requireNonNull(eventName);
    this.startsAt = Objects.requireNonNull(startsAt);
    this.calendar = Objects.requireNonNull(calendar);
    this.targetTimestamp = Objects.requireNonNull(targetTimestamp);
  }

  @Override
  public void execute(Model model, View view) {

  }
}
