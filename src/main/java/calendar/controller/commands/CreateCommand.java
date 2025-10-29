package calendar.controller.commands;

import calendar.controller.Command;
import calendar.model.Model;
import calendar.view.View;
import java.time.LocalDateTime;

public class CreateCommand implements Command {
  private final String subject;
  private final LocalDateTime startsAt;
  private final LocalDateTime endsAt;

  public CreateCommand(String subject, LocalDateTime startsAt, LocalDateTime endsAt) {
    this.subject = subject;
    this.startsAt = startsAt;
    this.endsAt = endsAt;
  }

  @Override
  public void execute(Model model, View view) {
    model.createEvent(builder -> {
      builder.subject(subject).startsAt(startsAt).endsAt(endsAt);
    });
  }
}
