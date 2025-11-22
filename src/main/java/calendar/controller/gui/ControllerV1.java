package calendar.controller.gui;

import calendar.controller.gui.commands.NextMonthCommand;
import calendar.controller.gui.commands.PreviousMonthCommand;
import calendar.model.Event;
import calendar.model.Model;
import calendar.view.gui.View;
import calendar.view.gui.v1.ViewConfiguration;
import calendar.view.gui.v1.ViewFormat;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TimeZone;

public class ControllerV1 implements Controller, ActionListener {
  private final Model model;
  private final View view;
  private final HashMap<Action, Command> commands;

  public ControllerV1(Model model, View view) {
    this.model = Objects.requireNonNull(model);

    this.view = Objects.requireNonNull(view);
    this.view.addActionListener(this);

    this.commands = new HashMap<>();
    this.commands.put(Action.NEXT_MONTH, new NextMonthCommand(this.model, this.view));
    this.commands.put(Action.PREVIOUS_MONTH, new PreviousMonthCommand(this.model, this.view));
  }

  @Override
  public void go() {
    initializeModel();
    initializeView();

    view.display();
  }

  private void initializeModel() {
    model.createCalendar("default", TimeZone.getDefault());
    model.useCalendar("default");

    createDummyEvents();
  }

  private void initializeView() {
    ViewConfiguration viewConfiguration = this.view.getViewConfiguration();

    viewConfiguration.setCalendars(model.getCalendars());
    viewConfiguration.setViewFormat(ViewFormat.MONTH);

    YearMonth yearMonth = viewConfiguration.getCurrentYearMonth();
    viewConfiguration.setEvents(groupEvents(yearMonth, model.eventsInRange(
        yearMonth.atDay(1).atStartOfDay(),
        yearMonth.atEndOfMonth().plusDays(1).atStartOfDay()
    )));
  }

  private Map<Integer, List<Event>> groupEvents(YearMonth yearMonth, List<Event> events) {
    Map<Integer, List<Event>> groupedEvents = new HashMap<>();
    for (int i = 1; i <= yearMonth.atEndOfMonth().getDayOfMonth(); i++) {
      groupedEvents.put(i, new ArrayList<>());
    }

    for (Event event : events) {
      groupedEvents.get(event.startsAt().getDayOfMonth()).add(event);
    }

    return groupedEvents;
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

  @Override
  public void actionPerformed(ActionEvent e) {
    Command command = commands.get(Action.fromString(e.getActionCommand()));

    if (command == null) {
      throw new IllegalArgumentException("Unknown command: " + e.getActionCommand());
    }

    command.execute(e);
  }
}
