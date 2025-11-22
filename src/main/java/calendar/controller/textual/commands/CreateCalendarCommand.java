package calendar.controller.textual.commands;

import calendar.controller.textual.Command;
import calendar.model.Model;
import calendar.view.textual.View;
import java.util.Objects;
import java.util.TimeZone;

/**
 * This class represents the command to create a calendar.
 */
public class CreateCalendarCommand implements Command {
  private final String name;
  private final String area;
  private final String location;

  /**
   * The command needs to be initialized with an identifier for the new calendar it's timezone.
   *
   * @param name A String name of the calendar.
   * @param area A String timezone area of the calendar.
   * @param location A String timezone location of the calendar.
   */
  public CreateCalendarCommand(String name, String area, String location) {
    this.name = name;
    this.area = area;
    this.location = location;
  }

  @Override
  public void execute(Model model, View view) {
    String timeZoneStr = area + '/' + location;
    TimeZone timeZone = TimeZone.getTimeZone(timeZoneStr);

    if (!Objects.equals(timeZone.getID(), timeZoneStr)) {
      throw new IllegalArgumentException("Invalid time zone");
    }

    model.createCalendar(name, timeZone);
  }
}
