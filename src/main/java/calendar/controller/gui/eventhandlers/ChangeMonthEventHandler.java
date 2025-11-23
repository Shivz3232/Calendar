package calendar.controller.gui.eventhandlers;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.events.MonthChangedEvent;
import calendar.controller.gui.events.UpdateEventsEvent;
import calendar.model.Event;
import calendar.model.Model;
import calendar.view.gui.v1.events.ChangeMonthEvent;
import java.time.YearMonth;
import java.util.List;

public class ChangeMonthEventHandler {
  private final ControllerEventBus controllerEventBus;
  private final Model model;

  public ChangeMonthEventHandler(ControllerEventBus controllerEventBus, Model model) {
    this.controllerEventBus = controllerEventBus;
    this.model = model;
  }

  public void handleChangeMonthEvent(ChangeMonthEvent event) {
    YearMonth yearMonth = event.yearMonth;

    List<Event> events = model.eventsInRange(
        yearMonth.atDay(1).atStartOfDay(),
        yearMonth.atEndOfMonth().plusDays(1).atStartOfDay()
    );

    controllerEventBus.publish(new MonthChangedEvent(yearMonth));
    controllerEventBus.publish(new UpdateEventsEvent(events));
  }
}
