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

/**
 * This handler is responsible for handling events of editing a calendar event.
 */
public class EditEventHandler {
  private final ControllerEventBus controllerEventBus;
  private final Model model;

  /**
   * This simple constructor just sets the required fields.
   *
   * @param controllerEventBus The event bus to push messages back to the view.
   * @param model A Model to handle pass the domain logic handling.
   */
  public EditEventHandler(ControllerEventBus controllerEventBus, Model model) {
    this.controllerEventBus = controllerEventBus;
    this.model = model;
  }

  /**
   * Based on the edit scope uses the corresponding model method to update event(s).
   *
   * @param event An EditEventEvent instance holding the required details.
   */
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
        default:
          throw new IllegalStateException("Unknown event type: " + event.editType);
      }
    } catch (Exception e) {
      controllerEventBus.publish(new EditEventFailed(e.getMessage()));
      return;
    }

    controllerEventBus.publish(new EditEventSuccessful(event.updatedEvent));

    refreshView(event);
  }

  private void refreshView(EditEventEvent event) {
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
