package calendar.controller.gui.eventhandlers;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.events.MonthChangedEvent;
import calendar.controller.gui.events.UpdateEventsEvent;
import calendar.model.Event;
import calendar.model.Model;
import java.time.YearMonth;
import java.util.List;
import java.util.TimeZone;

public class CreateCalendarRequestEventHandler {
  private final ControllerEventBus controllerEventBus;
  private final Model model;

  public CreateCalendarRequestEventHandler(ControllerEventBus controllerEventBus, Model model) {
    this.controllerEventBus = controllerEventBus;
    this.model = model;
  }

  public void handleCreateCalendarRequest(
      calendar.view.gui.v1.events.CreateCalendarRequestEvent event) {
    model.createCalendar(event.name, TimeZone.getTimeZone(event.zoneId));
    model.useCalendar(event.name);

    refreshForMonth(YearMonth.now());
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
