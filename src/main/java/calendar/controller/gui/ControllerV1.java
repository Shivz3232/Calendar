package calendar.controller.gui;

import calendar.controller.gui.eventhandlers.ChangeMonthEventHandler;
import calendar.model.Model;
import calendar.view.gui.v1.ViewEventBus;
import calendar.view.gui.v1.events.ChangeMonthEvent;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.TimeZone;

public class ControllerV1 implements Controller {
  private final Model model;
  private final ControllerEventBus controllerEventBus;
  private final ViewEventBus viewEventBus;

  public ControllerV1(ControllerEventBus controllerEventBus, ViewEventBus viewEventBus,
                      Model model) {
    this.controllerEventBus = Objects.requireNonNull(controllerEventBus);
    this.viewEventBus = Objects.requireNonNull(viewEventBus);
    this.model = Objects.requireNonNull(model);
    initializeModel();

    registerViewEventHandlers();
  }

  @Override
  public void go() {
  }

  private void initializeModel() {
    model.createCalendar("default", TimeZone.getDefault());
    model.useCalendar("default");

    createDummyEvents();
  }

  private void createDummyEvents() {
    model.createEvent(b -> {
      b.subject("Test1");
      b.startsAt(LocalDateTime.parse("2025-11-15T10:00").atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(LocalDateTime.parse("2025-11-15T12:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(b -> {
      b.subject("Test3");
      b.startsAt(LocalDateTime.parse("2025-11-15T12:00").atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(LocalDateTime.parse("2025-11-15T13:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(b -> {
      b.subject("Test4");
      b.startsAt(LocalDateTime.parse("2025-11-15T13:00").atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(LocalDateTime.parse("2025-11-15T14:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(b -> {
      b.subject("Test5");
      b.startsAt(LocalDateTime.parse("2025-11-15T14:00").atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(LocalDateTime.parse("2025-11-15T15:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(b -> {
      b.subject("Test6");
      b.startsAt(LocalDateTime.parse("2025-11-15T15:00").atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(LocalDateTime.parse("2025-11-15T16:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(b -> {
      b.subject("Test7");
      b.startsAt(LocalDateTime.parse("2025-11-20T16:00").atZone(TimeZone.getDefault().toZoneId()));
      b.endsAt(LocalDateTime.parse("2025-11-20T17:00").atZone(TimeZone.getDefault().toZoneId()));
    });
  }

  private void registerViewEventHandlers() {
    viewEventBus.subscribe(ChangeMonthEvent.class,
        new ChangeMonthEventHandler(controllerEventBus, model)::handleChangeMonthEvent);
  }
}
