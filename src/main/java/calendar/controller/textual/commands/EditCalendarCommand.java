package calendar.controller.textual.commands;

import calendar.controller.textual.Command;
import calendar.model.Model;
import calendar.view.textual.View;
import java.util.Objects;
import java.util.TimeZone;

/**
 * This class represents the command to edit calendar.
 */
public class EditCalendarCommand implements Command {
  private final String calendarName;
  private final String property; // "name" or "timezone"
  private final String value;

  /**
   * Constructor for edit calendar command.
   *
   * @param calendarName the name of calendar
   * @param property the property to be edited
   * @param value the new value
   */
  public EditCalendarCommand(String calendarName, String property, String value) {
    this.calendarName = Objects.requireNonNull(calendarName);
    this.property = Objects.requireNonNull(property);
    this.value = Objects.requireNonNull(value);
  }

  @Override
  public void execute(Model model, View view) {
    switch (property.toLowerCase()) {

      case "name":
        {
          String newName = value.trim();
          if (newName.isEmpty()) {
            throw new IllegalArgumentException("New calendar name cannot be empty.");
          }
          model.renameCalendar(calendarName, newName);
          break;
        }

      case "timezone":
        {
          String tzId = value.trim();
          TimeZone tz = TimeZone.getTimeZone(tzId);
          if (!tz.getID().equals(tzId)) {
            throw new IllegalArgumentException("Invalid time zone: " + tzId);
          }
          model.updateCalendarTimezone(calendarName, tz);
          break;
        }

      default:
        throw new IllegalArgumentException(
            "Invalid property '" + property + "'. Allowed: 'name' or 'timezone'.");
    }
  }
}
