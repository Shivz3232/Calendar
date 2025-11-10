package calendar.controller.commands;

import calendar.controller.Command;
import calendar.model.Model;
import calendar.view.View;

public class UseCalendarCommand implements Command {
  private final String name;

  public UseCalendarCommand(String name) {
    this.name = name;
  }

  @Override
  public void execute(Model model, View view) {
    model.useCalendar(name);
  }
}
