package calendar.controller.textual.commands;

import calendar.controller.textual.Command;
import calendar.model.Model;
import calendar.view.textual.View;

/**
 * This class represents the command to use a calendar.
 */
public class UseCalendarCommand implements Command {
  private final String name;

  /**
   * Constructor for use calendar command.
   *
   * @param name the name of the calendar to be used
   */
  public UseCalendarCommand(String name) {
    this.name = name;
  }

  @Override
  public void execute(Model model, View view) {
    model.useCalendar(name);
  }
}
