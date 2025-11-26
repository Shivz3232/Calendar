package calendar.controller.gui.eventhandlers;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.events.CreateCalendarRequestEventFailed;
import calendar.controller.gui.events.CreateCalendarRequestEventSuccessful;
import calendar.controller.gui.events.MonthChangedEvent;
import calendar.controller.gui.events.UpdateEventsInMonth;
import calendar.model.Event;
import calendar.model.Model;
import calendar.view.gui.v1.events.CreateCalendarRequestEvent;
import java.time.YearMonth;
import java.util.List;
import java.util.TimeZone;

/**
 * Handles CreateCalendarRequestEvent from the view.
 */
public class CreateCalendarRequestEventHandler {

  private final ControllerEventBus controllerEventBus;
  private final Model model;

  /**
   * Constructor for CreateCalendarRequestEventHandler.
   *
   * @param controllerEventBus controllerEventBus
   * @param model model
   */
  public CreateCalendarRequestEventHandler(ControllerEventBus controllerEventBus, Model model) {
    this.controllerEventBus = controllerEventBus;
    this.model = model;
  }

  /**
   * Method to handle create calendar request.
   *
   * @param event CreateCalendarRequestEvent
   */
  public void handleCreateCalendarRequest(CreateCalendarRequestEvent event) {

    try {
      model.createCalendar(event.name, TimeZone.getTimeZone(event.zoneId));
      model.useCalendar(event.name);

      refreshForMonth(YearMonth.now());
    } catch (Exception e) {
      controllerEventBus.publish(new CreateCalendarRequestEventFailed(e.getMessage()));
      return;
    }

    controllerEventBus.publish(new CreateCalendarRequestEventSuccessful());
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
