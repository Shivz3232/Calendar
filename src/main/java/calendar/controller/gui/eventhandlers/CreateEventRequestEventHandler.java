package calendar.controller.gui.eventhandlers;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.events.MonthChangedEvent;
import calendar.controller.gui.events.UpdateEventsEvent;
import calendar.model.Event;
import calendar.model.Model;
import calendar.view.gui.v1.events.CreateEventRequestEvent;
import java.time.YearMonth;
import java.util.List;

public class CreateEventRequestEventHandler {
  private final ControllerEventBus controllerEventBus;
  private final Model model;

  public CreateEventRequestEventHandler(ControllerEventBus controllerEventBus, Model model) {
    this.controllerEventBus = controllerEventBus;
    this.model = model;
  }

  public void handleCreateEventRequest(CreateEventRequestEvent event) {
    // If not recurring (or missing recurrence info), create a single event
    boolean hasWeekdays = event.weekdays != null && !event.weekdays.isEmpty();
    boolean hasCount = event.repetition != null;
    boolean hasUntil = event.repeatUntil != null;

    if (!event.recurring || !hasWeekdays || (!hasCount && !hasUntil)) {
      model.createEvent(b -> {
        b.subject(event.subject);
        if (event.description != null) {
          b.description(event.description);
        }
        b.startsAt(event.startsAt);
        b.endsAt(event.endsAt);
      });
    } else if (hasCount) {
      // Recurring: weekdays + repetition count
      model.createEventSeries(builder -> {
        builder.subject(event.subject);
        if (event.description != null) {
          builder.description(event.description);
        }
        builder.startsAt(event.startsAt);
        builder.endsAt(event.endsAt);
      }, event.weekdays, event.repetition);
    } else {
      // Recurring: weekdays + repeat-until date
      model.createEventSeries(builder -> {
        builder.subject(event.subject);
        if (event.description != null) {
          builder.description(event.description);
        }
        builder.startsAt(event.startsAt);
        builder.endsAt(event.endsAt);
      }, event.weekdays, event.repeatUntil);
    }

    java.time.YearMonth monthOfEvent = java.time.YearMonth.from(event.startsAt);
    refreshForMonth(monthOfEvent);
  }

  private void refreshForMonth(YearMonth month) {
    List<Event> events = model.eventsInRange(
        month.atDay(1).atStartOfDay(),
        month.atEndOfMonth().plusDays(1).atStartOfDay()
    );

    controllerEventBus.publish(new UpdateEventsEvent(events));
    controllerEventBus.publish(new MonthChangedEvent(month));
  }
}
