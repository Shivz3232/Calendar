package controller.gui.eventhandlers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.eventhandlers.CreateEventRequestEventHandler;
import calendar.controller.gui.events.CreateEventRequestEventFailed;
import calendar.controller.gui.events.CreateEventRequestEventSuccessful;
import calendar.controller.gui.events.MonthChangedEvent;
import calendar.controller.gui.events.UpdateEventsInMonth;
import calendar.model.Event;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.view.gui.v1.events.CreateEventRequestEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;
import org.junit.Before;
import org.junit.Test;

/**
 * Test clas for CreateEventRequestEventHandler.
 */
public class CreateEventRequestEventHandlerTest {
  private MonthChangedEvent monthChangedEvent;
  private UpdateEventsInMonth updateEventsInMonthEvent;
  private CreateEventRequestEventSuccessful successEvent;
  private CreateEventRequestEventFailed failedEvent;
  private Model model;
  private CreateEventRequestEventHandler eventHandler;
  private ControllerEventBus eventBus;

  /**
   * Set up these fields before every test.
   */
  @Before
  public void setUp() {
    this.model = new ModelV1();
    this.eventBus = new ControllerEventBus();
    this.eventHandler = new CreateEventRequestEventHandler(eventBus, model);

    model.createCalendar("cal", TimeZone.getDefault());
    model.useCalendar("cal");

    eventBus.subscribe(MonthChangedEvent.class, this::monthChangedEventHandler);
    eventBus.subscribe(UpdateEventsInMonth.class, this::updateEventsEventHandler);
    eventBus.subscribe(CreateEventRequestEventSuccessful.class, this::createEventSuccessHandler);
    eventBus.subscribe(CreateEventRequestEventFailed.class, this::createEventFailedHandler);
  }

  @Test
  public void createSingleEventSuccess() {
    ZoneId zoneId = TimeZone.getDefault().toZoneId();
    ZonedDateTime start = LocalDateTime.parse("2025-11-10T10:00").atZone(zoneId);
    ZonedDateTime end = LocalDateTime.parse("2025-11-10T12:00").atZone(zoneId);

    CreateEventRequestEvent event = new CreateEventRequestEvent(
        "subj",
        null,
        start,
        end,
        false,
        null,
        null,
        null
    );

    eventHandler.handleCreateEventRequest(event);

    assertNotNull(successEvent);
    assertNull(failedEvent);
    assertEquals(YearMonth.of(2025, 11), monthChangedEvent.yearMonth);

    List<Event> events = model.filterEvents(e -> e.subject().equals("subj"));
    assertEquals(1, events.size());
  }

  @Test
  public void createDuplicateEventFails() {
    ZoneId zoneId = TimeZone.getDefault().toZoneId();
    ZonedDateTime start = LocalDateTime.parse("2025-11-10T10:00").atZone(zoneId);
    ZonedDateTime end = LocalDateTime.parse("2025-11-10T12:00").atZone(zoneId);

    model.createEvent(b -> {
      b.subject("subj");
      b.startsAt(start);
      b.endsAt(end);
    });

    CreateEventRequestEvent event = new CreateEventRequestEvent(
        "subj",
        null,
        start,
        end,
        false,
        null,
        null,
        null
    );

    eventHandler.handleCreateEventRequest(event);

    assertNull(successEvent);
    assertNotNull(failedEvent);
  }

  @Test
  public void createRecurringEventWithCount() {
    ZoneId zoneId = TimeZone.getDefault().toZoneId();
    LocalDate baseDate = LocalDate.of(2025, 10, 1);
    ZonedDateTime start = baseDate.atTime(10, 0).atZone(zoneId);
    ZonedDateTime end = baseDate.atTime(12, 0).atZone(zoneId);

    HashSet<DayOfWeek> days = new HashSet<>();
    days.add(DayOfWeek.WEDNESDAY);

    CreateEventRequestEvent event = new CreateEventRequestEvent(
        "recurring",
        "desc",
        start,
        end,
        true,
        days,
        5,
        null
    );

    eventHandler.handleCreateEventRequest(event);

    assertNotNull(successEvent);
    assertNull(failedEvent);
    assertEquals(YearMonth.of(2025, 10), monthChangedEvent.yearMonth);

    List<Event> events = model.filterEvents(e -> e.subject().equals("recurring"));
    org.junit.Assert.assertFalse(events.isEmpty());
  }

  private void monthChangedEventHandler(MonthChangedEvent monthChangedEvent) {
    this.monthChangedEvent = monthChangedEvent;
  }

  private void updateEventsEventHandler(UpdateEventsInMonth updateEventsInMonthEvent) {
    this.updateEventsInMonthEvent = updateEventsInMonthEvent;
  }

  private void createEventSuccessHandler(CreateEventRequestEventSuccessful event) {
    this.successEvent = event;
  }

  private void createEventFailedHandler(CreateEventRequestEventFailed event) {
    this.failedEvent = event;
  }
}
