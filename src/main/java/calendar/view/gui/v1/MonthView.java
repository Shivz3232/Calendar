package calendar.view.gui.v1;

import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class MonthView extends JPanel {
  private final ViewConfiguration configuration;

  private final JPanel[] headerCells;
  private final JPanel[][] contentCells;

  public MonthView(ViewConfiguration configuration) {
    super();
    this.configuration = configuration;

    setLayout(new GridLayout(7, 7));

    headerCells = new JPanel[7];
    contentCells = new JPanel[6][7];

    populateHeaderCells();
    populateContentCells();

    populateGrid();
  }

  private void populateHeaderCells() {
    for (int i = 0; i < 7; i++) {
      headerCells[i] = new JPanel();
      headerCells[i].setBorder(BorderFactory.createLineBorder(Color.GRAY));
      headerCells[i].setBackground(Color.LIGHT_GRAY);

      JLabel label = new JLabel(DayOfWeek.of(i + 1).toString());
      headerCells[i].add(label);
    }
  }

  private void populateContentCells() {
    YearMonth yearMonth = configuration.getYearMonth();

    LocalDate first = yearMonth.atDay(1);
    int firstDayOfWeek = first.getDayOfWeek().getValue();
    int daysInMonth = yearMonth.lengthOfMonth();

    for (int i = 0, cellIndex = 0; i < 6; i++) {
      for (int j = 0; j < 7; j++, cellIndex++) {
        contentCells[i][j] = new JPanel();
        contentCells[i][j].setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        contentCells[i][j].setBackground(Color.WHITE);

        int dayNumber = cellIndex - (firstDayOfWeek - 1) + 1;

        if (dayNumber >= 1 && dayNumber <= daysInMonth) {
          contentCells[i][j].add(new JLabel(String.valueOf(dayNumber)));
        }
      }
    }
  }

  private void populateGrid() {
    for (int i = 0; i < 7; i++) {
      for (int j = 0; j < 7; j++) {
        if (i == 0) {
          add(headerCells[j]);
        } else  {
          add(contentCells[i - 1][j]);
        }
      }
    }
  }
}
