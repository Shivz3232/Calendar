package calendar.view.gui.v1.components;

import calendar.controller.gui.ControllerEventBus;
import calendar.view.gui.v1.ViewEventBus;
import calendar.view.gui.v1.events.ActiveCalendarChangedEvent;
import calendar.view.gui.v1.events.ChangeMonthEvent;
import calendar.view.gui.v1.events.CreateCalendarRequestEvent;
import calendar.view.gui.v1.events.CreateEventRequestEvent;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * This class represents the main component hosting the month view.
 * It contains a header and a body.
 */
public class MonthView extends JPanel {

  private final JPanel header;
  private final JPanel body;
  private final Footer footer;

  private final ViewEventBus viewEventBus;
  private final ControllerEventBus controllerEventBus;

  /**
   * Initializes the month view with the required parameters.
   *
   * @param viewEventBus The event bus to receive messages from the view.
   * @param controllerEventBus The event bus to push messages to the view.
   */
  public MonthView(ViewEventBus viewEventBus, ControllerEventBus controllerEventBus) {
    super();
    this.viewEventBus = viewEventBus;
    this.controllerEventBus = controllerEventBus;

    setLayout(new BorderLayout());

    YearMonth yearMonth = YearMonth.now();

    this.header = new MonthHeader(viewEventBus, controllerEventBus, yearMonth);
    this.body = new MonthBody(viewEventBus, controllerEventBus);
    this.footer = new Footer(viewEventBus, controllerEventBus);

    viewEventBus.publish(new ChangeMonthEvent(yearMonth));

    add(header, BorderLayout.NORTH);
    add(body, BorderLayout.CENTER);
    add(footer, BorderLayout.SOUTH);
  }
}
