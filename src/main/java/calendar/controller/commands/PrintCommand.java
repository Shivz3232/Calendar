package calendar.controller.commands;

import calendar.controller.ICommand;
import calendar.model.IEvent;
import calendar.model.IModel;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class PrintCommand implements ICommand {
  private final LocalDateTime startsAt;
  private final LocalDateTime endsAt;

  public PrintCommand(LocalDateTime startsAt, LocalDateTime endsAt) {
    this.startsAt = Objects.requireNonNull(startsAt);
    this.endsAt = Objects.requireNonNull(endsAt);
  }

  @Override
  public void execute(IModel model) {
    List<IEvent> events = model.filterEvents(
        event -> (event.endsAt().equals(startsAt) || event.endsAt().isAfter(startsAt)) &&
            (event.startsAt().equals(endsAt) || event.startsAt().isBefore(endsAt)));

    for (IEvent event : events) {
      System.out.println(event.subject() + " - " + event.startsAt() + " - " + event.endsAt());
    }
  }
}
