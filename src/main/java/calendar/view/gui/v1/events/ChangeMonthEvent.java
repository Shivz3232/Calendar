package calendar.view.gui.v1.events;

import java.time.YearMonth;

/**
 * This class represents the high level event of trying to switch the active month.
 */
public class ChangeMonthEvent {
  public final YearMonth yearMonth;

  /**
   * Initializes the event with th required parameters.
   *
   * @param yearMonth The month caller desires to switch to.
   */
  public ChangeMonthEvent(YearMonth yearMonth) {
    this.yearMonth = yearMonth;
  }
}
