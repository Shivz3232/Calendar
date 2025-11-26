package controller.gui.eventhandlers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.eventhandlers.EditEventHandler;
import calendar.controller.gui.events.EditEventFailed;
import calendar.controller.gui.events.EditEventSuccessful;
import calendar.controller.gui.events.MonthChangedEvent;
import calendar.controller.gui.events.UpdateEventsInMonth;
import calendar.model.Event;
import calendar.model.EventBuilder;
import calendar.model.EventV1;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.view.gui.v1.events.EditEventEvent;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.List;
import java.util.TimeZone;
import org.junit.Before;
import org.junit.Test;

/**
 * This is a JUnit test class to test the EditEventHandler.
 */
public class EditEventHandlerTest {
  private MonthChangedEvent monthChangedEvent;
  private UpdateEventsInMonth updateEventsInMonthEvent;
  private EditEventSuccessful editEventSuccessfulEvent;
  private EditEventFailed editEventFailedEvent;

  private EventBuilder builder;
  private Model model;
  private EditEventHandler eventHandler;
  private ControllerEventBus eventBus;

  /**
   * Sets up the required parameters used for testing.
   */
  @Before
  public void setUp() {
    this.model = new ModelV1();
    this.eventBus = new ControllerEventBus();
    this.eventHandler = new EditEventHandler(eventBus, model);

    model.createCalendar("test", TimeZone.getDefault());
    model.useCalendar("test");

    this.builder = new EventV1.Builder();
    this.builder
        .subject("subject1")
        .startsAt(LocalDateTime.parse("2025-11-04T10:00").atZone(TimeZone.getDefault().toZoneId()))
        .endsAt(LocalDateTime.parse("2025-11-04T12:00").atZone(TimeZone.getDefault().toZoneId()));

    HashSet<DayOfWeek> daysOfWeek = new HashSet<>();
    daysOfWeek.add(DayOfWeek.WEDNESDAY);
    model.createEventSeries(c -> {
      c.subject("subject1");
      c.startsAt(builder.startsAt());
      c.endsAt(builder.endsAt());
    }, daysOfWeek, 4);

    eventBus.subscribe(MonthChangedEvent.class, this::monthChangedEventHandler);
    eventBus.subscribe(UpdateEventsInMonth.class, this::updateEventsEventHandler);
    eventBus.subscribe(EditEventFailed.class, this::editEventFailedEventHandler);
    eventBus.subscribe(EditEventSuccessful.class, this::editEventSuccessfulEventHandler);
  }

  @Test
  public void editSingleEvent() {
    EditEventEvent editEventEvent = new EditEventEvent(
        builder.subject("subject1")
            .startsAt(
                LocalDateTime.parse("2025-11-05T10:00").atZone(TimeZone.getDefault().toZoneId()))
            .endsAt(
                LocalDateTime.parse("2025-11-05T12:00").atZone(TimeZone.getDefault().toZoneId()))
            .build(),
        builder.subject("subject2")
            .build(),
        EditEventEvent.EditType.SINGLE
    );
    eventHandler.handle(editEventEvent);

    assertNotNull(this.editEventSuccessfulEvent);
    assertNull(this.editEventFailedEvent);
    assertEquals(YearMonth.of(builder.startsAt().getYear(), builder.startsAt().getMonth()),
        this.monthChangedEvent.yearMonth);

    List<Event> events = model.filterEvents(event -> event.subject().equals("subject2"));

    assertEquals(1, events.size());
  }

  //  @Test
  //  public void editEventsForward() {
  //    EditEventEvent editEventEvent = new EditEventEvent(
  //        builder.subject("subject1")
  //            .startsAt(
  //                LocalDateTime.parse("2025-11-05T10:00")
  //                  .atZone(TimeZone.getDefault().toZoneId()))
  //            .endsAt(
  //                LocalDateTime.parse("2025-11-05T12:00")
  //                  .atZone(TimeZone.getDefault().toZoneId()))
  //            .build(),
  //        builder.subject("subject2")
  //            .build(),
  //        EditEventEvent.EditType.FORWARD
  //    );
  //    eventHandler.handle(editEventEvent);
  //
  //    assertNotNull(this.editEventSuccessfulEvent);
  //    assertNull(this.editEventFailedEvent);
  //    assertEquals(YearMonth.of(builder.startsAt().getYear(), builder.startsAt().getMonth()),
  //        this.monthChangedEvent.yearMonth);
  //
  //    List<Event> events = model.filterEvents(event -> event.subject().equals("subject2"));
  //
  //    assertEquals(1, events.size());
  //  }

  private void editEventSuccessfulEventHandler(EditEventSuccessful editEventSuccessfulEvent) {
    this.editEventSuccessfulEvent = editEventSuccessfulEvent;
  }

  private void editEventFailedEventHandler(EditEventFailed editEventFailedEvent) {
    this.editEventFailedEvent = editEventFailedEvent;
  }

  private void monthChangedEventHandler(MonthChangedEvent monthChangedEvent) {
    this.monthChangedEvent = monthChangedEvent;
  }

  private void updateEventsEventHandler(UpdateEventsInMonth updateEventsInMonthEvent) {
    this.updateEventsInMonthEvent = updateEventsInMonthEvent;
  }
}
