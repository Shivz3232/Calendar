package calendar.controller.commands;

import calendar.controller.ICommand;
import calendar.model.IEvent;
import calendar.model.IModel;

public class CreateCommand implements ICommand {
  private final IEvent event;

  public CreateCommand(IEvent event) {
    this.event = event;
  }

  @Override
  public void execute(IModel model) {
    System.out.println("Successfully executed create event command");
  }
}
