package controller.gui.eventhandlers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.eventhandlers.CreateCalendarRequestEventHandler;
import calendar.controller.gui.events.CreateCalendarRequestEventFailed;
import calendar.controller.gui.events.CreateCalendarRequestEventSuccessful;
import calendar.controller.gui.events.MonthChangedEvent;
import calendar.controller.gui.events.UpdateEventsInMonth;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.view.gui.v1.events.CreateCalendarRequestEvent;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.TimeZone;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for CreateCalendarRequestEventHandler.
 */
public class CreateCalendarRequestEventHandlerTest {
  private MonthChangedEvent monthChangedEvent;
  private UpdateEventsInMonth updateEventsInMonthEvent;
  private CreateCalendarRequestEventSuccessful successEvent;
  private CreateCalendarRequestEventFailed failedEvent;
  private Model model;
  private CreateCalendarRequestEventHandler eventHandler;
  private ControllerEventBus eventBus;

  /**
   * Set up these fields before every test.
   */
  @Before
  public void setUp() {
    this.model = new ModelV1();
    this.eventBus = new ControllerEventBus();
    this.eventHandler = new CreateCalendarRequestEventHandler(eventBus, model);

    eventBus.subscribe(MonthChangedEvent.class, this::monthChangedEventHandler);
    eventBus.subscribe(UpdateEventsInMonth.class, this::updateEventsEventHandler);
    eventBus.subscribe(CreateCalendarRequestEventSuccessful.class,
        this::createCalendarSuccessHandler);
    eventBus.subscribe(CreateCalendarRequestEventFailed.class, this::createCalendarFailedHandler);
  }

  @Test
  public void createCalendarSuccess() {
    CreateCalendarRequestEvent event =
        new CreateCalendarRequestEvent("cal", ZoneId.systemDefault());

    eventHandler.handleCreateCalendarRequest(event);

    assertNotNull(successEvent);
    assertNull(failedEvent);
    assertEquals(YearMonth.now(), monthChangedEvent.yearMonth);
    assertEquals(0, updateEventsInMonthEvent.events.size());
  }

  @Test
  public void createCalendarDuplicateFails() {
    model.createCalendar("cal", TimeZone.getDefault());

    CreateCalendarRequestEvent event =
        new CreateCalendarRequestEvent("cal", ZoneId.systemDefault());

    eventHandler.handleCreateCalendarRequest(event);

    assertNull(successEvent);
    assertNotNull(failedEvent);
  }

  private void monthChangedEventHandler(MonthChangedEvent monthChangedEvent) {
    this.monthChangedEvent = monthChangedEvent;
  }

  private void updateEventsEventHandler(UpdateEventsInMonth updateEventsInMonthEvent) {
    this.updateEventsInMonthEvent = updateEventsInMonthEvent;
  }

  private void createCalendarSuccessHandler(CreateCalendarRequestEventSuccessful event) {
    this.successEvent = event;
  }

  private void createCalendarFailedHandler(CreateCalendarRequestEventFailed event) {
    this.failedEvent = event;
  }
}
