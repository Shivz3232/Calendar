package controller.gui.eventhandlers;

import static org.junit.Assert.assertEquals;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.eventhandlers.ChangeMonthEventHandler;
import calendar.controller.gui.events.MonthChangedEvent;
import calendar.controller.gui.events.UpdateEventsInMonth;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.view.gui.v1.events.ChangeMonthEvent;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.TimeZone;
import org.junit.Before;
import org.junit.Test;

/**
 * This is a JUnit test class to test the ChangeMonthEventHandler.
 */
public class ChangeMonthEventHandlerTest {
  private MonthChangedEvent monthChangedEvent;
  private UpdateEventsInMonth updateEventsInMonthEvent;
  private Model model;
  private ChangeMonthEventHandler eventHandler;
  private ControllerEventBus eventBus;

  /**
   * Sets up the required parameters used for testing.
   */
  @Before
  public void setUp() {
    this.model = new ModelV1();
    this.eventBus = new ControllerEventBus();
    this.eventHandler = new ChangeMonthEventHandler(eventBus, model);

    model.createCalendar("test", TimeZone.getDefault());
    model.useCalendar("test");

    eventBus.subscribe(MonthChangedEvent.class, this::monthChangedEventHandler);
    eventBus.subscribe(UpdateEventsInMonth.class, this::updateEventsEventHandler);
  }

  @Test
  public void handle() {
    HashSet<DayOfWeek> daysOfWeek = new HashSet<>();
    daysOfWeek.add(DayOfWeek.WEDNESDAY);

    model.createEventSeries(c -> {
      c.subject("subject");
      c.startsAt(LocalDateTime.parse("2025-10-01T10:00").atZone(TimeZone.getDefault().toZoneId()));
      c.endsAt(LocalDateTime.parse("2025-10-01T12:00").atZone(TimeZone.getDefault().toZoneId()));
    }, daysOfWeek, 20);

    ChangeMonthEvent event = new ChangeMonthEvent(YearMonth.of(2025, 11));
    eventHandler.handle(event);

    assertEquals(YearMonth.of(2025, 11), monthChangedEvent.yearMonth);
    assertEquals(4, updateEventsInMonthEvent.events.size());
  }

  private void monthChangedEventHandler(MonthChangedEvent monthChangedEvent) {
    this.monthChangedEvent = monthChangedEvent;
  }

  private void updateEventsEventHandler(UpdateEventsInMonth updateEventsInMonthEvent) {
    this.updateEventsInMonthEvent = updateEventsInMonthEvent;
  }
}
