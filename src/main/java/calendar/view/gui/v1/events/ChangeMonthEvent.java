package calendar.view.gui.v1.events;

import java.time.YearMonth;

public class ChangeMonthEvent {
  public final YearMonth yearMonth;

  public ChangeMonthEvent(YearMonth yearMonth) {
    this.yearMonth = yearMonth;
  }
}
