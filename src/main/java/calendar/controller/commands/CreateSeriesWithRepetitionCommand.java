package calendar.controller.commands;

import calendar.controller.ICommand;
import calendar.model.IEvent;
import calendar.model.IModel;
import java.time.DayOfWeek;
import java.util.HashSet;

public class CreateSeriesWithRepetitionCommand implements ICommand {
  private final IEvent event;
  private final HashSet<DayOfWeek> weekdays;
  private final int repetition;

  public CreateSeriesWithRepetitionCommand(IEvent event, HashSet<DayOfWeek> weekdays, int repetition) {
    this.event = event;
    this.weekdays = weekdays;
    this.repetition = repetition;
  }

  @Override
  public void execute(IModel model) {
    model.createEventSeries(event, weekdays, repetition);
  }
}
