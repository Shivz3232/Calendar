package calendar.view.gui.v1;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.YearMonth;

public class ViewConfiguration {
  private ViewFormat viewFormat;
  private final LocalDateTime now;

  public ViewConfiguration(ViewFormat viewFormat) {
    this.viewFormat = viewFormat;
    this.now = LocalDateTime.now();
  }

  public ViewFormat getViewFormat() {
    return viewFormat;
  }

  public void setViewFormat(ViewFormat viewFormat) {
    this.viewFormat = viewFormat;
  }

  public LocalDate getToday() {
    return now.toLocalDate();
  }

  public int getYear() {
    return now.getYear();
  }

  public Month getMonth() {
    return now.getMonth();
  }

  public YearMonth getYearMonth() {
    return YearMonth.of(now.getYear(), now.getMonth());
  }

  public int getDayOfMonth() {
    return now.getDayOfMonth();
  }
}
