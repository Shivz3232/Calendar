package calendar.controller.gui.events;

import java.time.YearMonth;
import java.util.Objects;

/**
 * This class represents the event pushed by the controller to notify the view(s) of a successful
 * month change.
 */
public class MonthChangedEvent {
  public final YearMonth yearMonth;

  /**
   * A simple constructor setting the required fields.
   *
   * @param yearMonth Target month.
   */
  public MonthChangedEvent(YearMonth yearMonth) {
    this.yearMonth = Objects.requireNonNull(yearMonth);
  }
}
