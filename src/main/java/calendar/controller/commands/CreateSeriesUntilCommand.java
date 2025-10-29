package calendar.controller.commands;

import calendar.controller.Command;
import calendar.model.Model;
import calendar.view.View;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;

public class CreateSeriesUntilCommand implements Command {
  private final String subject;
  private final LocalDateTime startsAt;
  private final LocalDateTime endsAt;
  private final HashSet<DayOfWeek> weekdays;
  private final LocalDate repeatUntil;

  public CreateSeriesUntilCommand(String subject, LocalDateTime startsAt, LocalDateTime endsAt,
                                  HashSet<DayOfWeek> weekdays, LocalDate repeatUntil) {
    this.subject = subject;
    this.startsAt = startsAt;
    this.endsAt = endsAt;
    this.weekdays = weekdays;
    this.repeatUntil = repeatUntil;
  }

  @Override
  public void execute(Model model, View view) {
    model.createEventSeries(builder -> {
      builder.subject(subject).startsAt(startsAt).endsAt(endsAt);
    }, weekdays, repeatUntil);
  }
}
