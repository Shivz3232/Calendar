package calendar.view.gui.v1;

import java.awt.Color;
import java.awt.Font;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class Header extends JPanel {
  public Header() {
    super();
    setLayout(new BoxLayout(this, BoxLayout.X_AXIS));

    setBackground(Color.WHITE);

    JLabel activeMonthLabel = new JLabel("October 2025");
    activeMonthLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

    JButton previousMonthButton = new IconButton("assets/previousMonth.png", 16, "previousMonth");
    JButton nextMonthButton = new IconButton("assets/nextMonth.png", 16, "nextMonth");

    add(previousMonthButton);
    add(Box.createHorizontalStrut(10));

    add(Box.createHorizontalGlue());
    add(activeMonthLabel);
    add(Box.createHorizontalGlue());

    add(Box.createHorizontalStrut(10));
    add(nextMonthButton);
  }
}
