package calendar.view.gui.v1.components;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.events.MonthChangedEvent;
import calendar.view.gui.v1.ViewEventBus;
import calendar.view.gui.v1.events.ChangeMonthEvent;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * This class represents the header component in the month view.
 * It shows the active month and year and allows for moving the next and previous months.
 */
public class MonthHeader extends JPanel implements ActionListener {
  private final String previousMonthActionCommand = "previous_month";
  private final String nextMonthActionCommand = "next_month";
  private final JLabel activeYearMonthLabel;
  private final JButton previousMonthButton;
  private final JButton nextMonthButton;
  private final ViewEventBus viewEventBus;
  private final ControllerEventBus controllerEventBus;
  private YearMonth activeYearMonth;

  /**
   * Initializes the component with the required parameters.
   *
   * @param viewEventBus       The event bus to receive messages from the view.
   * @param controllerEventBus The event bus to push messages to the view.
   * @param yearMonth          A month to start with.
   */
  public MonthHeader(ViewEventBus viewEventBus, ControllerEventBus controllerEventBus,
                     YearMonth yearMonth) {
    super();

    this.viewEventBus = viewEventBus;
    this.controllerEventBus = controllerEventBus;
    this.activeYearMonth = yearMonth;

    setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
    setBackground(Color.WHITE);

    this.activeYearMonthLabel =
        new JLabel(formatMonthName(activeYearMonth));
    this.activeYearMonthLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

    this.previousMonthButton =
        new IconButton("assets/previousMonth.png", 16, previousMonthActionCommand);
    this.previousMonthButton.addActionListener(this);

    this.nextMonthButton = new IconButton("assets/nextMonth.png", 16, nextMonthActionCommand);
    this.nextMonthButton.addActionListener(this);

    add(this.previousMonthButton);
    add(Box.createHorizontalStrut(10));

    add(Box.createHorizontalGlue());
    add(this.activeYearMonthLabel);
    add(Box.createHorizontalGlue());

    add(Box.createHorizontalStrut(10));
    add(this.nextMonthButton);

    registerControllerEventHandlers();
  }

  private static String formatMonthName(YearMonth ym) {
    return ym.getMonth().getDisplayName(TextStyle.FULL, Locale.getDefault())
        + " " + ym.getYear();
  }

  private void registerControllerEventHandlers() {
    controllerEventBus.subscribe(MonthChangedEvent.class, this::handleMonthChangedEvent);
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    switch (e.getActionCommand()) {
      case previousMonthActionCommand:
        viewEventBus.publish(new ChangeMonthEvent(activeYearMonth.minusMonths(1)));
        return;
      case nextMonthActionCommand:
        viewEventBus.publish(new ChangeMonthEvent(activeYearMonth.plusMonths(1)));
        return;
      default:
    }
  }

  private void handleMonthChangedEvent(MonthChangedEvent event) {
    this.activeYearMonth = event.yearMonth;
    updateLabel();
  }

  private void updateLabel() {
    activeYearMonthLabel.setText(formatMonthName(activeYearMonth));
    activeYearMonthLabel.repaint();
  }
}
