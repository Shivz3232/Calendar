package calendar.controller.gui;

import calendar.controller.gui.eventhandlers.ActiveCalendarChangedEventHandler;
import calendar.controller.gui.eventhandlers.ChangeMonthEventHandler;
import calendar.controller.gui.eventhandlers.CreateCalendarRequestEventHandler;
import calendar.controller.gui.eventhandlers.CreateEventRequestEventHandler;
import calendar.controller.gui.eventhandlers.EditEventHandler;
import calendar.model.Model;
import calendar.util.EventBus;
import calendar.view.gui.v1.ViewEventBus;
import calendar.view.gui.v1.events.ActiveCalendarChangedEvent;
import calendar.view.gui.v1.events.ChangeMonthEvent;
import calendar.view.gui.v1.events.CreateCalendarRequestEvent;
import calendar.view.gui.v1.events.CreateEventRequestEvent;
import calendar.view.gui.v1.events.EditEventEvent;
import java.util.Objects;
import java.util.TimeZone;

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
   * @param viewEventBus       An event bus for the views to communicate with the controller.
   * @param model              A model that will be used for the domain logic.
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
  }

  private void registerViewEventHandlers() {
    viewEventBus.subscribe(ChangeMonthEvent.class,
        new ChangeMonthEventHandler(controllerEventBus, model)::handle);

    viewEventBus.subscribe(EditEventEvent.class,
        new EditEventHandler(controllerEventBus, model)::handle);

    viewEventBus.subscribe(CreateCalendarRequestEvent.class,
        new CreateCalendarRequestEventHandler(
            controllerEventBus, model)::handleCreateCalendarRequest);

    viewEventBus.subscribe(CreateEventRequestEvent.class,
        new CreateEventRequestEventHandler(controllerEventBus, model)::handleCreateEventRequest);

    viewEventBus.subscribe(ActiveCalendarChangedEvent.class,
        new ActiveCalendarChangedEventHandler(
            controllerEventBus, model)::handleActiveCalendarChanged);
  }
}
