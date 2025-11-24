package calendar.controller.gui.eventhandlers;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.events.EditEventFailed;
import calendar.controller.gui.events.EditEventSuccessful;
import calendar.controller.gui.events.MonthChangedEvent;
import calendar.controller.gui.events.UpdateEventsInMonth;
import calendar.model.Event;
import calendar.model.Model;
import calendar.view.gui.v1.events.EditEventEvent;
import java.time.YearMonth;
import java.util.List;

public class EditEventHandler {
  private final ControllerEventBus controllerEventBus;
  private final Model model;

  public EditEventHandler(ControllerEventBus controllerEventBus, Model model) {
    this.controllerEventBus = controllerEventBus;
    this.model = model;
  }

  public void handle(EditEventEvent event) {
    try {
      switch (event.editType) {
        case SINGLE:
          model.editEvent(event.originalEvent, event.updatedEvent);
          break;
        case FORWARD:
          model.editEventsForward(event.originalEvent, event.updatedEvent);
          break;
        case SERIES:
          model.editEventSeries(event.originalEvent, event.updatedEvent);
          break;
      }
    } catch (Exception e) {
      controllerEventBus.publish(new EditEventFailed(e.getMessage()));
      return;
    }

    controllerEventBus.publish(new EditEventSuccessful(event.updatedEvent));

    YearMonth yearMonth = YearMonth.of(event.updatedEvent.startsAt().getYear(),
        event.updatedEvent.startsAt().getMonth());

    List<Event> events = model.eventsInRange(
        yearMonth.atDay(1).atStartOfDay(),
        yearMonth.atEndOfMonth().plusDays(1).atStartOfDay()
    );

    controllerEventBus.publish(new MonthChangedEvent(yearMonth));
    controllerEventBus.publish(new UpdateEventsInMonth(events));
  }
}
