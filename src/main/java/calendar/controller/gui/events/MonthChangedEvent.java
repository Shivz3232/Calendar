package calendar.controller.gui.events;

import java.time.YearMonth;
import java.util.Objects;

public class MonthChangedEvent {
  public final YearMonth yearMonth;

  public MonthChangedEvent(YearMonth yearMonth) {
    this.yearMonth = Objects.requireNonNull(yearMonth);
  }
}
