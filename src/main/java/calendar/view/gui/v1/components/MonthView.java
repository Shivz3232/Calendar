package calendar.view.gui.v1.components;

import calendar.controller.gui.ControllerEventBus;
import calendar.view.gui.v1.ViewEventBus;
import calendar.view.gui.v1.events.ChangeMonthEvent;
import java.awt.BorderLayout;
import java.time.YearMonth;
import javax.swing.JPanel;

public class MonthView extends JPanel {
  private final JPanel header;
  private final JPanel body;

  private final ViewEventBus viewEventBus;
  private final ControllerEventBus controllerEventBus;

  public MonthView(ViewEventBus viewEventBus, ControllerEventBus controllerEventBus) {
    super();
    this.viewEventBus = viewEventBus;
    this.controllerEventBus = controllerEventBus;

    setLayout(new BorderLayout());

    YearMonth yearMonth = YearMonth.now();

    this.header = new MonthHeader(viewEventBus, controllerEventBus, yearMonth);
    this.body = new MonthBody(viewEventBus, controllerEventBus, yearMonth);

    viewEventBus.publish(new ChangeMonthEvent(yearMonth));

    add(this.header, BorderLayout.NORTH);
    add(this.body, BorderLayout.CENTER);
  }
}

