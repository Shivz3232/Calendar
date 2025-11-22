package calendar.view.gui.v1;

import calendar.controller.gui.Action;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.time.YearMonth;
import java.util.Objects;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class Header extends JPanel {
  private final ViewConfiguration configuration;
  private final ActionListener actionListener;

  public Header(ViewConfiguration configuration, ActionListener actionListener) {
    super();
    this.configuration = Objects.requireNonNull(configuration);
    this.actionListener = Objects.requireNonNull(actionListener);

    setLayout(new BoxLayout(this, BoxLayout.X_AXIS));

    setBackground(Color.WHITE);

    YearMonth activeYearMonth = this.configuration.getActiveYearMonth();

    JLabel activeMonthLabel = new JLabel(activeYearMonth.getMonth().toString() + " " + activeYearMonth.getYear());
    activeMonthLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

    JButton previousMonthButton = new IconButton("assets/previousMonth.png", 16, Action.PREVIOUS_MONTH);
    previousMonthButton.addActionListener(actionListener);

    JButton nextMonthButton = new IconButton("assets/nextMonth.png", 16, Action.NEXT_MONTH);
    nextMonthButton.addActionListener(actionListener);

    add(previousMonthButton);
    add(Box.createHorizontalStrut(10));

    add(Box.createHorizontalGlue());
    add(activeMonthLabel);
    add(Box.createHorizontalGlue());

    add(Box.createHorizontalStrut(10));
    add(nextMonthButton);
  }
}
