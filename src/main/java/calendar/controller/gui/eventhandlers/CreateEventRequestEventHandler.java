package calendar.controller.gui.eventhandlers;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.events.CreateEventRequestEventFailed;
import calendar.controller.gui.events.CreateEventRequestEventSuccessful;
import calendar.controller.gui.events.MonthChangedEvent;
import calendar.controller.gui.events.UpdateEventsInMonth;
import calendar.model.Event;
import calendar.model.Model;
import calendar.view.gui.v1.events.CreateEventRequestEvent;
import java.time.YearMonth;
import java.util.List;

/**
 * Handles CreateEventRequestEvent from the view.
 */
public class CreateEventRequestEventHandler {

  private final ControllerEventBus controllerEventBus;
  private final Model model;

  /**
   * Constructor for CreateEventRequestEventHandler.
   *
   * @param controllerEventBus ControllerEventBus
   * @param model model
   */
  public CreateEventRequestEventHandler(ControllerEventBus controllerEventBus, Model model) {
    this.controllerEventBus = controllerEventBus;
    this.model = model;
  }

  /**
   * Method to handle CreateEventRequest.
   *
   * @param event CreateEventRequestEvent
   */
  public void handleCreateEventRequest(CreateEventRequestEvent event) {

    try {
      boolean hasWeekdays = event.recurring && event.weekdays != null && !event.weekdays.isEmpty();
      boolean hasCount = event.repetition != null;
      boolean hasUntil = event.repeatUntil != null;

      if (!event.recurring || (!hasCount && !hasUntil)) {
        model.createEvent(b -> {
          b.subject(event.subject);
          if (event.description != null) {
            b.description(event.description);
          }
          b.startsAt(event.startsAt);
          b.endsAt(event.endsAt);
        });
      } else if (hasCount) {
        model.createEventSeries(builder -> {
          builder.subject(event.subject);
          if (event.description != null) {
            builder.description(event.description);
          }
          builder.startsAt(event.startsAt);
          builder.endsAt(event.endsAt);
        }, event.weekdays, event.repetition);
      } else {
        model.createEventSeries(builder -> {
          builder.subject(event.subject);
          if (event.description != null) {
            builder.description(event.description);
          }
          builder.startsAt(event.startsAt);
          builder.endsAt(event.endsAt);
        }, event.weekdays, event.repeatUntil);
      }

      YearMonth month = YearMonth.from(event.startsAt);
      refreshForMonth(month);

    } catch (Exception e) {
      controllerEventBus.publish(new CreateEventRequestEventFailed(e.getMessage()));
      return;
    }

    controllerEventBus.publish(new CreateEventRequestEventSuccessful());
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
