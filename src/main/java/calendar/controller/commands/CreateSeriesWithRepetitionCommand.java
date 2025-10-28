package calendar.controller.commands;

import calendar.controller.ICommand;
import calendar.model.IModel;
import calendar.view.IView;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.HashSet;

public class CreateSeriesWithRepetitionCommand implements ICommand {
  private final String subject;
  private final LocalDateTime startsAt;
  private final LocalDateTime endsAt;
  private final HashSet<DayOfWeek> weekdays;
  private final int repetition;

  public CreateSeriesWithRepetitionCommand(String subject, LocalDateTime startsAt,
                                           LocalDateTime endsAt, HashSet<DayOfWeek> weekdays,
                                           int repetition) {
    this.subject = subject;
    this.startsAt = startsAt;
    this.endsAt = endsAt;
    this.weekdays = weekdays;
    this.repetition = repetition;
  }

  @Override
  public void execute(IModel model, IView view) {
    model.createEventSeries(builder -> {
      builder.subject(subject).startsAt(startsAt).endsAt(endsAt);
    }, weekdays, repetition);
  }
}
