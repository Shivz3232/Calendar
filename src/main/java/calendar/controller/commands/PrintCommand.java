package calendar.controller.commands;

import calendar.controller.ICommand;
import calendar.model.IEvent;
import calendar.model.IModel;
import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.Objects;

public class PrintCommand implements ICommand {
  private final LocalDateTime startsAt;
  private final LocalDateTime endsAt;

  public PrintCommand(LocalDateTime startsAt, LocalDateTime endsAt) {
    this.startsAt = Objects.requireNonNull(startsAt);
    this.endsAt = endsAt;
  }

  @Override
  public void execute(IModel model) {
    Iterator<IEvent> iterator = model.allEvents(startsAt, endsAt);
    while (iterator.hasNext()) {
      IEvent event = iterator.next();
      System.out.println(event.subject());
    };
  }
}
