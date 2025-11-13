package calendar.controller.commands;

import calendar.controller.Command;
import calendar.model.Event;
import calendar.model.Model;
import calendar.view.View;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.TimeZone;
import java.util.function.Consumer;

/**
 * This class represents the command used to print all events in a given range by the controller.
 */
public class PrintCommand implements Command {
  private final LocalDateTime startsAt;
  private final LocalDateTime endsAt;

  /**
   * Initializes the print command with the observation window.
   *
   * @param startsAt The beginning timestamp of the observation window.
   * @param endsAt   The ending timestamp of the observation window.
   */
  public PrintCommand(LocalDateTime startsAt, LocalDateTime endsAt) {
    this.startsAt = Objects.requireNonNull(startsAt);
    this.endsAt = Objects.requireNonNull(endsAt);
  }

  @Override
  public void execute(Model model, View view) {
    Consumer<View> printer = model.printEventsInRange(startsAt, endsAt);
    printer.accept(view);
  }
}
