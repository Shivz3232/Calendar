package calendar.view.gui.v1;

import calendar.model.Event;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public class ViewConfiguration {
  private final LocalDateTime now;
  private ViewFormat viewFormat;
  private List<String> calendars;
  private Map<Integer, List<Event>> events;
  private YearMonth activeMonth;

  public ViewConfiguration() {
    this.now = LocalDateTime.now();
    this.activeMonth = YearMonth.of(now.getYear(), now.getMonth());
  }

  public ViewFormat getViewFormat() {
    return viewFormat;
  }

  public void setViewFormat(ViewFormat viewFormat) {
    this.viewFormat = viewFormat;
  }

  public int getCurrentYear() {
    return now.getYear();
  }

  public Month getCurrentMonth() {
    return now.getMonth();
  }

  public YearMonth getCurrentYearMonth() {
    return YearMonth.of(now.getYear(), now.getMonth());
  }

  public YearMonth getActiveYearMonth() {
    return this.activeMonth;
  }

  public void setActiveYearMonth(YearMonth activeYearMonth) {
    this.activeMonth = activeYearMonth;
  }

  public void setCalendars(List<String> calendars) {
    this.calendars = calendars;
  }

  public void setEvents(Map<Integer, List<Event>> events) {
    this.events = events;
  }

  public Map<Integer, List<Event>> getEvents() {
    return this.events;
  }
}
