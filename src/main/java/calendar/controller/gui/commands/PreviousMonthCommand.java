package calendar.controller.gui.commands;

import calendar.controller.gui.Command;
import calendar.controller.gui.util.GroupEvents;
import calendar.model.Model;
import calendar.view.gui.View;
import calendar.view.gui.v1.ViewConfiguration;
import java.awt.event.ActionEvent;
import java.time.YearMonth;

public class PreviousMonthCommand implements Command {
  private final Model model;
  private final View view;

  public PreviousMonthCommand(Model model, View view) {
    this.model = model;
    this.view = view;
  }

  @Override
  public void execute(ActionEvent event) {
    ViewConfiguration viewConfiguration = this.view.getViewConfiguration();

    YearMonth yearMonth =
        viewConfiguration.getActiveYearMonth().minusMonths(1);

    viewConfiguration.setActiveYearMonth(yearMonth);
    viewConfiguration.setEvents(GroupEvents.group(yearMonth, model.eventsInRange(
        yearMonth.atDay(1).atStartOfDay(),
        yearMonth.atEndOfMonth().plusDays(1).atStartOfDay()
    )));

    view.reDraw();
  }
}
