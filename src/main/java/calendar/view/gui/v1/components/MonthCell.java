package calendar.view.gui.v1.components;

import calendar.controller.gui.ControllerEventBus;
import calendar.model.Event;
import calendar.view.gui.v1.ViewEventBus;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * This class represents a Swing component for a cell in the month view grid.
 * It is responsible for hosting the events that fall on the day assigned to the cell.
 */
public class MonthCell extends JPanel {
  private static final Color ACTIVE_BG = Color.WHITE;
  private static final Color ACTIVE_FG = Color.BLACK;

  private static final Color INACTIVE_BG = new Color(245, 245, 245);
  private static final Color INACTIVE_FG = new Color(150, 150, 150);

  private static final Color ACTIVE_BORDER = new Color(200, 200, 200);
  private static final Color INACTIVE_BORDER = new Color(225, 225, 225);

  private final ViewEventBus viewEventBus;
  private final ControllerEventBus controllerEventBus;

  private final JLabel dayLabel;
  private final JPanel eventsPanel;

  private boolean active;

  private List<Event> events = new ArrayList<>();
  private LocalDate date;

  /**
   * Initializes the component with the required parameters.
   *
   * @param viewEventBus       The event bus to receive messages from the view.
   * @param controllerEventBus The event bus to push messages to the view.
   */
  public MonthCell(ViewEventBus viewEventBus, ControllerEventBus controllerEventBus) {
    super(new BorderLayout());

    this.viewEventBus = viewEventBus;
    this.controllerEventBus = controllerEventBus;

    dayLabel = new JLabel("", SwingConstants.LEFT);
    dayLabel.setFont(dayLabel.getFont().deriveFont(Font.BOLD));
    dayLabel.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
    dayLabel.setOpaque(true);

    eventsPanel = new JPanel();
    eventsPanel.setLayout(new BoxLayout(eventsPanel, BoxLayout.Y_AXIS));
    eventsPanel.setOpaque(true);

    JScrollPane scrollPane = new JScrollPane(eventsPanel);
    scrollPane.setBorder(null);
    scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    scrollPane.getVerticalScrollBar().setUnitIncrement(12);

    add(dayLabel, BorderLayout.NORTH);
    add(scrollPane, BorderLayout.CENTER);
    setBorder(BorderFactory.createLineBorder(INACTIVE_BORDER, 1));

    updateColors();
  }

  /**
   * Allows for toggling the cell between active and inactive states.
   *
   * @param active A boolean state.
   */
  public void setActive(boolean active) {
    this.active = active;
    updateColors();
  }

  /**
   * The date represented by the cell can be updated using this method.
   *
   * @param date The LocalDate represented by the cell.
   */
  public void setDate(LocalDate date) {
    this.date = Objects.requireNonNull(date);
  }

  /**
   * Update the set of events hosted by this cell.
   *
   * @param events A list of events.
   */
  public void setEvents(List<Event> events) {
    this.events = Objects.requireNonNull(events);
  }

  /**
   * A method to refresh the cell by revalidating and repainting.
   */
  public void update() {
    if (date != null) {
      dayLabel.setText(String.valueOf(date.getDayOfMonth()));
    }

    eventsPanel.removeAll();
    events.sort(this::compareEvents);
    for (Event event : events) {
      eventsPanel.add(buildEventLabel(event));
    }

    eventsPanel.revalidate();
    eventsPanel.repaint();
  }

  private void updateColors() {
    Color bg = active ? ACTIVE_BG : INACTIVE_BG;
    setBackground(bg);
    dayLabel.setBackground(bg);

    Color borderColor = active ? ACTIVE_BORDER : INACTIVE_BORDER;
    setBorder(BorderFactory.createLineBorder(borderColor));

    Color fg = active ? ACTIVE_FG : INACTIVE_FG;
    dayLabel.setForeground(fg);

    eventsPanel.setBackground(bg);
  }

  private JLabel buildEventLabel(Event event) {
    JLabel label = new JLabel("• " + event.subject()
        + " "
        + event.startsAt().format(DateTimeFormatter.ofPattern("h:mm a"))
        + " - "
        + event.endsAt().format(DateTimeFormatter.ofPattern("h:mm a")));
    label.setFont(label.getFont().deriveFont(11f));
    label.setBorder(BorderFactory.createEmptyBorder(0, 8, 2, 6));
    label.setOpaque(false);
    label.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        Window parent = SwingUtilities.getWindowAncestor(MonthCell.this);
        new EventDetailsDialog(parent, event, viewEventBus, controllerEventBus).setVisible(true);
      }
    });

    return label;
  }

  private int compareEvents(Event o1, Event o2) {
    if (o1.startsAt().isBefore(o2.startsAt())) {
      return -1;
    } else if (o1.startsAt().equals(o2.startsAt())) {
      if (o1.endsAt().isBefore(o2.endsAt())) {
        return -1;
      } else if (o1.endsAt().equals(o2.endsAt())) {
        return o1.subject().compareTo(o2.subject());
      } else {
        return 1;
      }
    } else {
      return 1;
    }
  }
}
