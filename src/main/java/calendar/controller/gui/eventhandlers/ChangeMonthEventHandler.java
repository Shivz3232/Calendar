package calendar.controller.gui.eventhandlers;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.events.MonthChangedEvent;
import calendar.controller.gui.events.UpdateEventsInMonth;
import calendar.model.Event;
import calendar.model.Model;
import calendar.view.gui.v1.events.ChangeMonthEvent;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;

/**
 * This handler is responsible for handling events of changing the active month of a view.
 */
public class ChangeMonthEventHandler {
  private final ControllerEventBus controllerEventBus;
  private final Model model;

  /**
   * This simple constructor just sets the required fields.
   *
   * @param controllerEventBus The event bus to push messages back to the view.
   * @param model A Model to handle pass the domain logic handling.
   */
  public ChangeMonthEventHandler(ControllerEventBus controllerEventBus, Model model) {
    this.controllerEventBus = Objects.requireNonNull(controllerEventBus);
    this.model = Objects.requireNonNull(model);
  }

  /**
   * Responds with a confirmation and set of events for that month.
   *
   * @param event A ChangeMonthEvent instance holding desired new month.
   */
  public void handle(ChangeMonthEvent event) {
    YearMonth yearMonth = event.yearMonth;

    List<Event> events = model.eventsInRange(
        yearMonth.atDay(1).atStartOfDay(),
        yearMonth.atEndOfMonth().plusDays(1).atStartOfDay()
    );

    controllerEventBus.publish(new MonthChangedEvent(yearMonth));
    controllerEventBus.publish(new UpdateEventsInMonth(events));
  }
}
