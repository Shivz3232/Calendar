package controller.gui.eventhandlers;

import static org.junit.Assert.assertEquals;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.eventhandlers.ActiveCalendarChangedEventHandler;
import calendar.controller.gui.events.MonthChangedEvent;
import calendar.controller.gui.events.UpdateEventsInMonth;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.view.gui.v1.events.ActiveCalendarChangedEvent;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.TimeZone;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for ActiveCalendarChangedEventHandler.
 */
public class ActiveCalendarChangedEventHandlerTest {
  private MonthChangedEvent monthChangedEvent;
  private UpdateEventsInMonth updateEventsInMonthEvent;
  private Model model;
  private ActiveCalendarChangedEventHandler eventHandler;
  private ControllerEventBus eventBus;

  /**
   * Set up these fields before every test.
   */
  @Before
  public void setUp() {
    this.model = new ModelV1();
    this.eventBus = new ControllerEventBus();
    this.eventHandler = new ActiveCalendarChangedEventHandler(eventBus, model);

    model.createCalendar("cal1", TimeZone.getDefault());
    model.createCalendar("cal2", TimeZone.getDefault());

    YearMonth current = YearMonth.now();
    LocalDateTime start = LocalDateTime.of(current.getYear(), current.getMonthValue(), 5, 10, 0);
    LocalDateTime end = LocalDateTime.of(current.getYear(), current.getMonthValue(), 5, 12, 0);

    model.useCalendar("cal2");
    model.createEvent(b -> {
      b.subject("subject");
      b.startsAt(start.atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(end.atZone(TimeZone.getDefault().toZoneId()));
    });

    model.useCalendar("cal1");

    eventBus.subscribe(MonthChangedEvent.class, this::monthChangedEventHandler);
    eventBus.subscribe(UpdateEventsInMonth.class, this::updateEventsEventHandler);
  }

  @Test
  public void handleActiveCalendarChanged() {
    ActiveCalendarChangedEvent event = new ActiveCalendarChangedEvent("cal2");
    eventHandler.handleActiveCalendarChanged(event);

    assertEquals(YearMonth.now(), monthChangedEvent.yearMonth);
    assertEquals(1, updateEventsInMonthEvent.events.size());
  }

  private void monthChangedEventHandler(MonthChangedEvent monthChangedEvent) {
    this.monthChangedEvent = monthChangedEvent;
  }

  private void updateEventsEventHandler(UpdateEventsInMonth updateEventsInMonthEvent) {
    this.updateEventsInMonthEvent = updateEventsInMonthEvent;
  }
}
