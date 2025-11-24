package calendar.controller.gui;

import calendar.controller.gui.eventhandlers.ChangeMonthEventHandler;
import calendar.controller.gui.eventhandlers.EditEventHandler;
import calendar.controller.gui.events.MonthChangedEvent;
import calendar.controller.gui.events.UpdateEventsInMonth;
import calendar.model.Event;
import calendar.model.Model;
import calendar.view.gui.v1.ViewEventBus;
import calendar.view.gui.v1.events.ActiveCalendarChangedEvent;
import calendar.view.gui.v1.events.ChangeMonthEvent;
import calendar.view.gui.v1.events.CreateCalendarRequestEvent;
import calendar.view.gui.v1.events.CreateEventRequestEvent;
import calendar.view.gui.v1.events.EditEventEvent;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;
import java.util.TimeZone;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ControllerV1 implements Controller {
  private final Model model;
  private final ControllerEventBus controllerEventBus;
  private final ViewEventBus viewEventBus;

  public ControllerV1(ControllerEventBus controllerEventBus, ViewEventBus viewEventBus,
                      Model model) {
    this.controllerEventBus = Objects.requireNonNull(controllerEventBus);
    this.viewEventBus = Objects.requireNonNull(viewEventBus);
    this.model = Objects.requireNonNull(model);
    initializeModel();

    registerViewEventHandlers();
  }

  @Override
  public void go() {
    // GUI controller doesn't need to do anything on go; view is already displayed.
  }

  private void initializeModel() {
    model.createCalendar("default", TimeZone.getDefault());
    model.useCalendar("default");

    createDummyEvents();
  }

  private void createDummyEvents() {
    model.createEvent(b -> {
      b.subject(IntStream.range(1, 110)
          .mapToObj(i ->"x")
          .collect(Collectors.joining()));
      b.startsAt(LocalDateTime.parse("2025-11-15T10:00")
          .atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(LocalDateTime.parse("2025-11-15T12:00")
          .atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(b -> {
      b.subject("Test3");
      b.startsAt(LocalDateTime.parse("2025-11-15T12:00")
          .atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(LocalDateTime.parse("2025-11-15T13:00")
          .atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(b -> {
      b.subject("Test4");
      b.startsAt(LocalDateTime.parse("2025-11-15T13:00")
          .atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(LocalDateTime.parse("2025-11-15T14:00")
          .atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(b -> {
      b.subject("Test5");
      b.startsAt(LocalDateTime.parse("2025-11-15T14:00")
          .atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(LocalDateTime.parse("2025-11-15T15:00")
          .atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(b -> {
      b.subject("Test6");
      b.startsAt(LocalDateTime.parse("2025-11-15T15:00")
          .atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(LocalDateTime.parse("2025-11-15T16:00")
          .atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(b -> {
      b.subject("Test7");
      b.startsAt(LocalDateTime.parse("2025-11-20T16:00")
          .atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(LocalDateTime.parse("2025-11-20T17:00")
          .atZone(TimeZone.getDefault().toZoneId()));
    });
  }

  private void registerViewEventHandlers() {
    viewEventBus.subscribe(ChangeMonthEvent.class,
        new ChangeMonthEventHandler(controllerEventBus, model)::handle);

    // Create calendar from footer
    viewEventBus.subscribe(CreateCalendarRequestEvent.class, this::handleCreateCalendarRequest);

    // Create event from footer
    viewEventBus.subscribe(CreateEventRequestEvent.class, this::handleCreateEventRequest);

    // Change active calendar from dropdown
    viewEventBus.subscribe(ActiveCalendarChangedEvent.class, this::handleActiveCalendarChanged);

    viewEventBus.subscribe(EditEventEvent.class,
        new EditEventHandler(controllerEventBus, model)::handle);
  }

  private void handleCreateCalendarRequest(CreateCalendarRequestEvent event) {
    model.createCalendar(event.name, TimeZone.getTimeZone(event.zoneId));
    model.useCalendar(event.name);

    refreshForMonth(YearMonth.now());
  }

  private void handleActiveCalendarChanged(ActiveCalendarChangedEvent event) {
    model.useCalendar(event.calendarName);

    refreshForMonth(YearMonth.now());
  }

  private void handleCreateEventRequest(CreateEventRequestEvent event) {
    model.createEvent(b -> {
      b.subject(event.subject);
      b.startsAt(event.startsAt);
      b.endsAt(event.endsAt);
      // You can extend this builder with recurrence options later.
    });

    YearMonth monthOfEvent = YearMonth.from(event.startsAt);
    refreshForMonth(monthOfEvent);
  }

  private void refreshForMonth(YearMonth month) {
    List<Event> events = model.eventsInRange(
        month.atDay(1).atStartOfDay(),
        month.atEndOfMonth().plusDays(1).atStartOfDay()
    );

    controllerEventBus.publish(new UpdateEventsInMonth(events));
    controllerEventBus.publish(new MonthChangedEvent(month));
  }
}
