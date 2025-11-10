package calendar.controller.commands;

import calendar.controller.Command;
import calendar.model.Event;
import calendar.model.Model;
import calendar.view.View;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;
import java.util.TimeZone;

/**
 * This class represents the command used to print all events in a given range by the controller.
 */
public class PrintCommand implements Command {
  private final ZonedDateTime startsAt;
  private final ZonedDateTime endsAt;

  /**
   * Initializes the print command with the observation window.
   *
   * @param startsAt The beginning timestamp of the observation window.
   * @param endsAt   The ending timestamp of the observation window.
   */
  public PrintCommand(LocalDateTime startsAt, LocalDateTime endsAt) {
    this.startsAt = Objects.requireNonNull(startsAt).atZone(TimeZone.getDefault().toZoneId());
    this.endsAt = Objects.requireNonNull(endsAt).atZone(TimeZone.getDefault().toZoneId());
  }

  @Override
  public void execute(Model model, View view) {
    List<Event> events = model.filterEvents(
        event -> (event.endsAt().equals(startsAt) || event.endsAt().isAfter(startsAt))
            && (event.startsAt().equals(endsAt) || event.startsAt().isBefore(endsAt)));

    sortEvents(events);

    for (Event event : events) {
      view.render(event.subject())
          .render(" - ")
          .render(event.startsAt().withZoneSameInstant(TimeZone.getDefault().toZoneId())
              .toLocalDateTime().toString())
          .render(" - ")
          .render(event.endsAt().withZoneSameInstant(TimeZone.getDefault().toZoneId())
              .toLocalDateTime().toString())
          .render("\n");
    }
  }

  private void sortEvents(List<Event> events) {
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
}
