package calendar.controller.gui;

import calendar.controller.gui.eventhandlers.ChangeMonthEventHandler;
import calendar.controller.gui.eventhandlers.CreateCalendarRequestEventHandler;
import calendar.controller.gui.eventhandlers.EditEventHandler;
import calendar.controller.gui.events.MonthChangedEvent;
import calendar.controller.gui.events.UpdateEventsInMonth;
import calendar.model.Event;
import calendar.model.Model;
import calendar.util.EventBus;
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

/**
 * This version of the controller handles a GUI view.
 *
 * <p>This controller uses the Publish-Subscribe pattern to exchange messages with the View.
 *
 * <p>Messages from the view are received from the viewEventBus and pushed through the
 * controllerEventBus.
 */
public class ControllerV1 {
  private final Model model;
  private final ControllerEventBus controllerEventBus;
  private final EventBus viewEventBus;

  /**
   * This constructor along with setting the required fields, creates a default calendar
   * in the model with the system timezone.
   *
   * <p>It also registers itself onto the view event bus for the concerned events.
   *
   * @param controllerEventBus An event bus for the controller to push messages to the view.
   * @param viewEventBus An event bus for the views to communicate with the controller.
   * @param model A model that will be used for the domain logic.
   */
  public ControllerV1(ControllerEventBus controllerEventBus, ViewEventBus viewEventBus,
                      Model model) {
    this.controllerEventBus = Objects.requireNonNull(controllerEventBus);
    this.viewEventBus = Objects.requireNonNull(viewEventBus);
    this.model = Objects.requireNonNull(model);
    initializeModel();

    registerViewEventHandlers();
  }

  private void initializeModel() {
    model.createCalendar("default", TimeZone.getDefault());
    model.useCalendar("default");

    createDummyEvents();
  }

  private void createDummyEvents() {
    model.createEvent(b -> {
      b.subject(IntStream.range(1, 110).mapToObj(i -> "x").collect(Collectors.joining()));
      b.startsAt(LocalDateTime.parse("2025-11-15T10:00").atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(LocalDateTime.parse("2025-11-15T12:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(b -> {
      b.subject("Test3");
      b.startsAt(LocalDateTime.parse("2025-11-15T12:00").atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(LocalDateTime.parse("2025-11-15T13:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(b -> {
      b.subject("Test4");
      b.startsAt(LocalDateTime.parse("2025-11-15T13:00").atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(LocalDateTime.parse("2025-11-15T14:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(b -> {
      b.subject("Test5");
      b.startsAt(LocalDateTime.parse("2025-11-15T14:00").atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(LocalDateTime.parse("2025-11-15T15:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(b -> {
      b.subject("Test6");
      b.startsAt(LocalDateTime.parse("2025-11-15T15:00").atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(LocalDateTime.parse("2025-11-15T16:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(b -> {
      b.subject("Test7");
      b.startsAt(LocalDateTime.parse("2025-11-20T16:00").atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(LocalDateTime.parse("2025-11-20T17:00").atZone(TimeZone.getDefault().toZoneId()));
    });
  }

  private void registerViewEventHandlers() {
    viewEventBus.subscribe(ChangeMonthEvent.class,
        new ChangeMonthEventHandler(controllerEventBus, model)::handle);

    // Create calendar from footer
    viewEventBus.subscribe(CreateCalendarRequestEvent.class,
        new CreateCalendarRequestEventHandler(controllerEventBus, model)::handleCreateCalendarRequest);

    // Create event from footer
    viewEventBus.subscribe(CreateEventRequestEvent.class, this::handleCreateEventRequest);

    // Change active calendar from dropdown
    viewEventBus.subscribe(ActiveCalendarChangedEvent.class, this::handleActiveCalendarChanged);

    viewEventBus.subscribe(EditEventEvent.class,
        new EditEventHandler(controllerEventBus, model)::handle);
  }

  private void handleActiveCalendarChanged(ActiveCalendarChangedEvent event) {
    model.useCalendar(event.calendarName);

    refreshForMonth(YearMonth.now());
  }

  private void handleCreateEventRequest(CreateEventRequestEvent event) {
    model.createEvent(b -> {
      b.subject(event.subject);
      if (event.description != null) {
        b.description(event.description);
      }
      b.startsAt(event.startsAt);
      b.endsAt(event.endsAt);
      // You can extend this builder with recurrence options later.
    });

    YearMonth monthOfEvent = YearMonth.from(event.startsAt);
    refreshForMonth(monthOfEvent);
  }


  private void refreshForMonth(YearMonth month) {
    List<Event> events = model.eventsInRange(month.atDay(1).atStartOfDay(),
        month.atEndOfMonth().plusDays(1).atStartOfDay());

    controllerEventBus.publish(new UpdateEventsInMonth(events));
    controllerEventBus.publish(new MonthChangedEvent(month));
  }
}
