package calendar.view.gui.v1.components;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.events.MonthChangedEvent;
import calendar.controller.gui.events.UpdateEventsInMonth;
import calendar.model.Event;
import calendar.view.gui.v1.ViewEventBus;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * This class represents the body holding the day cells in a month view.
 * It follows a grid size of 6 X 7. Starting the weekdays from Monday.
 * The days outside the active month are automatically greyed out and cannot be acted upon.
 * Whenever the month is changed, this component only updates the contained,
 * cells improving on performance.
 */
public class MonthBody extends JPanel {
  private final int numRows = 6;
  private final int numCols = 7;
  private final ViewEventBus viewEventBus;
  private final ControllerEventBus controllerEventBus;
  private final MonthCell[][] dayCells;
  private YearMonth activeYearMonth;
  private Map<Integer, List<Event>> events;

  /**
   * Initializes the component with the required parameters.
   *
   * @param viewEventBus       The event bus to receive messages from the view.
   * @param controllerEventBus The event bus to push messages to the view.
   */
  public MonthBody(ViewEventBus viewEventBus, ControllerEventBus controllerEventBus) {
    super(new BorderLayout());

    this.viewEventBus = viewEventBus;
    this.controllerEventBus = controllerEventBus;

    this.dayCells = buildDayCells();

    add(buildWeekDaysPanel(), BorderLayout.NORTH);
    add(buildDaysPanel(), BorderLayout.CENTER);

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

    for (int row = 0, cellIndex = 0; row < 6; row++) {
      for (int col = 0; col < 7; col++, cellIndex++) {
        panel.add(dayCells[row][col]);
      }
    }

    return panel;
  }

  private void updateCells() {
    if (this.activeYearMonth == null || this.events == null) {
      return;
    }

    LocalDate first = this.activeYearMonth.atDay(1);
    int firstDayOfWeek = first.getDayOfWeek().getValue();  // 1–7 (Mon–Sun)

    for (int row = 0, cellIndex = 0; row < numRows; row++) {
      for (int col = 0; col < numCols; col++, cellIndex++) {
        int dayNumber = cellIndex - (firstDayOfWeek - 1) + 1;

        boolean active = dayNumber >= 1 && dayNumber <= this.activeYearMonth.lengthOfMonth();
        LocalDate date = getCellDate(dayNumber);
        List<Event> dayEvents = active
            ? this.events.getOrDefault(dayNumber, new ArrayList<>()) : new ArrayList<>();

        MonthCell cell = dayCells[row][col];

        cell.setActive(active);
        cell.setDate(date);
        cell.setEvents(dayEvents);

        cell.update();
      }
    }

    revalidate();
    repaint();
  }

  private void registerControllerEventHandlers() {
    controllerEventBus.subscribe(MonthChangedEvent.class, this::handleMonthChangedEvent);
    controllerEventBus.subscribe(UpdateEventsInMonth.class, this::handleUpdateEventsEvent);
  }

  private MonthCell[][] buildDayCells() {
    MonthCell[][] cells = new MonthCell[6][7];

    for (int row = 0; row < numRows; row++) {
      for (int col = 0; col < numCols; col++) {
        cells[row][col] = new MonthCell(viewEventBus, controllerEventBus);
      }
    }

    return cells;
  }

  private void handleMonthChangedEvent(MonthChangedEvent event) {
    this.activeYearMonth = event.yearMonth;
  }

  private void handleUpdateEventsEvent(UpdateEventsInMonth event) {
    this.events = groupEvents(this.activeYearMonth, event.events);
    updateCells();
  }

  private LocalDate getCellDate(int dayNumber) {
    if (dayNumber < 1) {
      return this.activeYearMonth.atDay(1).minusDays(Math.abs(dayNumber) + 1);
    } else if (dayNumber > this.activeYearMonth.lengthOfMonth()) {
      return this.activeYearMonth.atDay(1).plusDays(Math.abs(dayNumber) - 1);
    } else {
      return this.activeYearMonth.atDay(dayNumber);
    }
  }

  private Map<Integer, List<Event>> groupEvents(YearMonth yearMonth, List<Event> events) {
    Map<Integer, List<Event>> groupedEvents = new HashMap<>();
    for (int i = 1; i <= yearMonth.atEndOfMonth().getDayOfMonth(); i++) {
      groupedEvents.put(i, new ArrayList<>());
    }

    for (Event event : events) {
      groupedEvents.get(event.startsAt().getDayOfMonth()).add(event);
    }

    return groupedEvents;
  }
}
