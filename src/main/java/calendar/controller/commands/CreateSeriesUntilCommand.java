package calendar.controller.commands;

import calendar.controller.ICommand;
import calendar.model.IEvent;
import calendar.model.IModel;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;

public class CreateSeriesUntilCommand implements ICommand {
  private final IEvent event;
  private final HashSet<DayOfWeek> weekdays;
  private final LocalDate repeatUntil;

  public  CreateSeriesUntilCommand(IEvent event, HashSet<DayOfWeek> weekdays, LocalDate repeatUntil) {
    this.event = Objects.requireNonNull(event);
    this.weekdays = Objects.requireNonNull(weekdays);
    this.repeatUntil = Objects.requireNonNull(repeatUntil);
  }

  @Override
  public void execute(IModel model) {
    model.createEventSeries(event, weekdays, repeatUntil);
  }
}
