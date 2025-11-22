package calendar.view.gui.v1.components;

import calendar.model.Event;
import calendar.view.gui.v1.ViewConfiguration;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MonthView extends JPanel {
  private final ViewConfiguration configuration;
  private final ActionListener actionListener;
  private final MonthCell[][] dayCells = new MonthCell[6][7];

  public MonthView(ViewConfiguration configuration, ActionListener actionListener) {
    this.configuration = configuration;
    this.actionListener = actionListener;

    setLayout(new BorderLayout());

    add(buildHeaderPanel(), BorderLayout.NORTH);
    add(buildDaysPanel(), BorderLayout.CENTER);
  }

  private JPanel buildHeaderPanel() {
    JPanel header = new JPanel(new GridLayout(1, 7));
    header.setBackground(Color.LIGHT_GRAY);

    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE");

    for (DayOfWeek dow : DayOfWeek.values()) {
      JLabel label = new JLabel(dow.getDisplayName(TextStyle.SHORT, Locale.getDefault()), SwingConstants.CENTER);
      label.setFont(label.getFont().deriveFont(Font.BOLD));

      JPanel wrapper = new JPanel(new BorderLayout());
      wrapper.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, Color.GRAY));
      wrapper.add(label);
      header.add(wrapper);
    }

    return header;
  }

  private JPanel buildDaysPanel() {
    JPanel panel = new JPanel(new GridLayout(6, 7));

    YearMonth yearMonth = configuration.getActiveYearMonth();
    LocalDate first = yearMonth.atDay(1);
    int firstDayOfWeek = first.getDayOfWeek().getValue();  // 1–7 (Mon–Sun)
    int daysInMonth = yearMonth.lengthOfMonth();

    Map<Integer, List<Event>> events = configuration.getEvents();

    for (int row = 0, cellIndex = 0; row < 6; row++) {
      for (int col = 0; col < 7; col++, cellIndex++) {

        int dayNumber = cellIndex - (firstDayOfWeek - 1) + 1;

        boolean active = dayNumber >= 1 && dayNumber <= daysInMonth;
        LocalDate date = active ? yearMonth.atDay(dayNumber) : null;
        List<Event> dayEvents = active ?
            events.getOrDefault(dayNumber, List.of()) :
            List.of();

        MonthCell cell = new MonthCell(active, dayEvents, date);
        dayCells[row][col] = cell;

        panel.add(cell);
      }
    }

    return panel;
  }
}

