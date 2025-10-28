package calendar.controller.commands;

import calendar.controller.ICommand;
import calendar.model.IModel;
import calendar.view.IView;
import java.time.LocalDateTime;

public class CreateCommand implements ICommand {
  private final String subject;
  private final LocalDateTime startsAt;
  private final LocalDateTime endsAt;

  public CreateCommand(String subject, LocalDateTime startsAt, LocalDateTime endsAt) {
    this.subject = subject;
    this.startsAt = startsAt;
    this.endsAt = endsAt;
  }

  @Override
  public void execute(IModel model, IView view) {
    model.createEvent(builder -> {
      builder.subject(subject).startsAt(startsAt).endsAt(endsAt);
    });
  }
}
