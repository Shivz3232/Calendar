package calendar.view.gui.v1.components;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.events.MonthChangedEvent;
import calendar.controller.gui.events.UpdateEventsEvent;
import calendar.model.Event;
import calendar.view.gui.v1.ViewEventBus;
import calendar.view.gui.v1.events.ChangeMonthEvent;
import calendar.view.gui.v1.util.GroupEvents;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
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

public class MonthBody extends JPanel {
  private JPanel header;
  private JPanel body;

  private final MonthCell[][] dayCells;

  private YearMonth activeYearMonth;
  private Map<Integer, List<Event>> events;

  private final ViewEventBus viewEventBus;
  private final ControllerEventBus controllerEventBus;

  public MonthBody(ViewEventBus viewEventBus, ControllerEventBus controllerEventBus, YearMonth yearMonth) {
    super();
    this.viewEventBus = viewEventBus;
    this.controllerEventBus = controllerEventBus;
    this.dayCells = new MonthCell[6][7];
    this.activeYearMonth = yearMonth;
    this.events = GroupEvents.group(this.activeYearMonth, List.of());

    setLayout(new BorderLayout());

    this.header = buildWeekDaysPanel();
    this.body = buildDaysPanel();

    add(this.header, BorderLayout.NORTH);
    add(this.body, BorderLayout.CENTER);

    registerControllerEventHandlers();
  }

  private JPanel buildWeekDaysPanel() {
    JPanel header = new JPanel(new GridLayout(1, 7));
    header.setBackground(Color.LIGHT_GRAY);

    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE");

    for (DayOfWeek dow : DayOfWeek.values()) {
      JLabel label = new JLabel(dow.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
          SwingConstants.CENTER);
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

    LocalDate first = this.activeYearMonth.atDay(1);
    int firstDayOfWeek = first.getDayOfWeek().getValue();  // 1–7 (Mon–Sun)
    int daysInMonth = this.activeYearMonth.lengthOfMonth();

    for (int row = 0, cellIndex = 0; row < 6; row++) {
      for (int col = 0; col < 7; col++, cellIndex++) {

        int dayNumber = cellIndex - (firstDayOfWeek - 1) + 1;

        boolean active = dayNumber >= 1 && dayNumber <= daysInMonth;
        LocalDate date = active ? this.activeYearMonth.atDay(dayNumber) : null;
        List<Event> dayEvents = active ?
            this.events.getOrDefault(dayNumber, List.of()) :
            List.of();

        MonthCell cell = new MonthCell(active, dayEvents, date);
        dayCells[row][col] = cell;

        panel.add(cell);
      }
    }

    return panel;
  }

  private void refreshView() {
    remove(this.body);

    this.body = buildDaysPanel();
    add(this.body, BorderLayout.CENTER);

    revalidate();
    repaint();
  }

  private void registerControllerEventHandlers() {
    controllerEventBus.subscribe(UpdateEventsEvent.class, this::handleUpdateEventsEvent);
    controllerEventBus.subscribe(MonthChangedEvent.class, this::handleMonthChangedEvent);
  }

  private void handleMonthChangedEvent(MonthChangedEvent event) {
    this.activeYearMonth = event.yearMonth;
    refreshView();
  }

  private void handleUpdateEventsEvent(UpdateEventsEvent event) {
    this.events = GroupEvents.group(activeYearMonth, event.events);
    refreshView();
  }
}
