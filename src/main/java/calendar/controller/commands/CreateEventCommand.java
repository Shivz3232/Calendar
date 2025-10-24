package calendar.controller.commands;

import calendar.controller.ICommand;
import calendar.model.event.Weekday;
import calendar.model.IModel;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;

public class CreateEventCommand implements ICommand {
  private final String subject;
  private final LocalDateTime startDate;
  private final boolean allDay;
  private final LocalDateTime endDate;
  private final HashSet<Weekday> weekdays;
  private final int repetition;
  private final LocalDateTime repeatUntil;

  private CreateEventCommand(String subject, LocalDateTime startDate, LocalDateTime endDate, boolean allDay, HashSet<Weekday> weekdays, int repetition, LocalDateTime repeatUntil) {
    this.subject = Objects.requireNonNull(subject);
    this.startDate = Objects.requireNonNull(startDate);
    this.endDate = endDate;
    this.allDay = allDay;
    this.weekdays = weekdays;
    this.repetition = repetition;
    this.repeatUntil = repeatUntil;

    validateParams();

    if (!weekdays.isEmpty() && repetition == 0 && repeatUntil == null) {
      throw new IllegalArgumentException("Malformed create event series command");
    }
  }

  @Override
  public void execute(IModel model) {
    System.out.println("Create event command executed with the following parameters:");
    System.out.println("subject: " + subject);
    System.out.println("startDate: " + startDate);
    System.out.println("endDate: " + endDate);
    System.out.println("allDay: " + allDay);
    System.out.println("weekdays: " + weekdays);
    System.out.println("repetition: " + repetition);
    System.out.println("repeatUntil: " + repeatUntil);
  }

  private void validateParams() {
    if (!allDay && (endDate == null || endDate.isBefore(startDate))) {
      throw new IllegalArgumentException("Invalid end date");
    }

    if (!weekdays.isEmpty()) {
      if (repetition == 0 && repeatUntil == null) {
        throw new IllegalArgumentException("Malformed create event series command");
      }

      if (repetition == 0 && repeatUntil.isBefore(endDate)) {
        throw new IllegalArgumentException("Repetition cannot be less than end date");
      } else if (repetition < 0) {
        throw new IllegalArgumentException("Invalid repetition");
      }
    }
  }

  public static CreateEventCommandBuilder getBuilder() {
    return new CreateEventCommandBuilder();
  }

  public static class CreateEventCommandBuilder {
    private String subject;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private boolean allDay;
    private HashSet<Weekday> weekdays;
    private int repetition;
    private LocalDateTime repeatUntil;

    public CreateEventCommandBuilder() {
      this.subject = null;
      this.startDate = null;
      this.allDay = false;
      this.endDate = null;
      this.weekdays = new HashSet<>();
      this.repetition = 0;
      this.repeatUntil = null;
    }

    public void subject(String subject) {
      this.subject = Objects.requireNonNull(subject);
    }

    public void startDate(LocalDateTime startDate) {
      this.startDate = Objects.requireNonNull(startDate);
    }

    public void endDate(LocalDateTime endDate) {
      this.endDate = endDate;
    }

    public void allDay(boolean allDay) {
      this.allDay = allDay;
    }

    public void weekdays(HashSet<Weekday> weekdays) {
      this.weekdays = Objects.requireNonNull(weekdays);
    }

    public void repetition(int repetition) {
      this.repetition = repetition;
    }

    public void repeatUntil(LocalDateTime repeatUntil) {
      this.repeatUntil = Objects.requireNonNull(repeatUntil);
    }

    public ICommand build() {
      return new CreateEventCommand(subject, startDate, endDate, allDay, weekdays, repetition, repeatUntil);
    }
  }
}
