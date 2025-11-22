package calendar.controller.gui.commands;

import calendar.controller.gui.Command;
import calendar.controller.gui.util.GroupEvents;
import calendar.model.Event;
import calendar.model.Model;
import calendar.view.gui.View;
import calendar.view.gui.v1.ViewConfiguration;
import java.awt.event.ActionEvent;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NextMonthCommand implements Command {
  private final Model model;
  private final View view;

  public NextMonthCommand(Model model, View view) {
    this.model = model;
    this.view = view;
  }

  @Override
  public void execute(ActionEvent event) {
    ViewConfiguration viewConfiguration = this.view.getViewConfiguration();

    YearMonth yearMonth =
        viewConfiguration.getActiveYearMonth().plusMonths(1);

    viewConfiguration.setActiveYearMonth(yearMonth);
    viewConfiguration.setEvents(GroupEvents.group(yearMonth, model.eventsInRange(
        yearMonth.atDay(1).atStartOfDay(),
        yearMonth.atEndOfMonth().plusDays(1).atStartOfDay()
    )));

    view.reDraw();
  }
}
