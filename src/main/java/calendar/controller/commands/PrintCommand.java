package calendar.controller.commands;

import calendar.controller.ICommand;
import calendar.model.IEvent;
import calendar.model.IModel;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class PrintCommand implements ICommand {
  private final Appendable writer;
  private final LocalDateTime startsAt;
  private final LocalDateTime endsAt;

  public PrintCommand(LocalDateTime startsAt, LocalDateTime endsAt, Appendable writer) {
    this.startsAt = Objects.requireNonNull(startsAt);
    this.endsAt = Objects.requireNonNull(endsAt);
    this.writer = Objects.requireNonNull(writer);
  }

  @Override
  public void execute(IModel model) {
    List<IEvent> events = model.filterEvents(
        event -> (event.endsAt().equals(startsAt) || event.endsAt().isAfter(startsAt)) &&
            (event.startsAt().equals(endsAt) || event.startsAt().isBefore(endsAt)));

    sortEvents(events);

    for (IEvent event : events) {
      write(event.subject() + " - " + event.startsAt() + " - " + event.endsAt() + "\n");
    }
  }

  private void sortEvents(List<IEvent> events) {
    events.sort((o1, o2) -> {
      if (o1.startsAt().isBefore(o2.startsAt())) {
        return -1;
      } else if (o1.startsAt().equals(o2.startsAt())) {
        if (o1.endsAt().isBefore(o2.endsAt())) {
          return -1;
        } else if (o1.endsAt().equals(o2.endsAt())) {
          return o1.subject().compareTo(o2.subject());
        } else {
          return 1;
        }
      } else {
        return 1;
      }
    });
  }

  private void write(String input) {
    try {
      writer.append(input);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
