package calendar.controller.gui.eventhandlers;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.events.MonthChangedEvent;
import calendar.controller.gui.events.UpdateEventsInMonth;
import calendar.model.Event;
import calendar.model.Model;
import calendar.view.gui.v1.events.ActiveCalendarChangedEvent;
import java.time.YearMonth;
import java.util.List;

/**
 * Handler for ActiveCalendarChangedEvent.
 */
public class ActiveCalendarChangedEventHandler {
  private final ControllerEventBus controllerEventBus;
  private final Model model;

  /**
   * Constructor for ActiveCalendarChangedEventHandler.
   *
   * @param controllerEventBus the controllerEventBus
   * @param model the model
   */
  public ActiveCalendarChangedEventHandler(ControllerEventBus controllerEventBus, Model model) {
    this.controllerEventBus = controllerEventBus;
    this.model = model;
  }

  /**
   * Method to change ActiveCalendar.
   *
   * @param event ActiveCalendarChangedEvent
   */
  public void handleActiveCalendarChanged(ActiveCalendarChangedEvent event) {
    model.useCalendar(event.calendarName);

    refreshForMonth(YearMonth.now());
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
