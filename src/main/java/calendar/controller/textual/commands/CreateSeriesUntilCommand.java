package calendar.controller.textual.commands;

import calendar.controller.textual.Command;
import calendar.model.Model;
import calendar.view.textual.View;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.TimeZone;

/**
 * This class represents the command used to create event series that repeats until a given
 * timestamp by the controller.
 */
public class CreateSeriesUntilCommand implements Command {
  private final String subject;
  private final ZonedDateTime startsAt;
  private final ZonedDateTime endsAt;
  private final HashSet<DayOfWeek> weekdays;
  private final LocalDate repeatUntil;

  /**
   * This constructor initialize the class with all the required parameters for creating
   * a series of events.
   *
   * @param subject The subject of the event to be created.
   * @param startsAt The start timestamp of the event to be created.
   * @param endsAt The end timestamp of the event to be created.
   * @param weekdays The weekdays the event should repeat.
   * @param repeatUntil The timestamp until which the event should repeat.
   */
  public CreateSeriesUntilCommand(String subject, LocalDateTime startsAt, LocalDateTime endsAt,
                                  HashSet<DayOfWeek> weekdays, LocalDate repeatUntil) {
    this.subject = subject;
    this.startsAt = Objects.requireNonNull(startsAt).atZone(TimeZone.getDefault().toZoneId());
    this.endsAt = Objects.requireNonNull(endsAt).atZone(TimeZone.getDefault().toZoneId());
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
