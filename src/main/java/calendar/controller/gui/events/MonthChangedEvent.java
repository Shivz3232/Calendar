package calendar.controller.gui.events;

import java.time.YearMonth;

public class MonthChangedEvent {
  public final YearMonth yearMonth;

  public MonthChangedEvent(YearMonth yearMonth) {
    this.yearMonth = yearMonth;
  }
}
