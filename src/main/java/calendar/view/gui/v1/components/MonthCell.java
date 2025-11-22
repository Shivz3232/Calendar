package calendar.view.gui.v1.components;

import calendar.model.Event;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;

public class MonthCell extends JPanel {
  private final boolean active;
  private final List<Event> events;
  private final LocalDate date;

  public MonthCell(boolean active, List<Event> events, LocalDate date) {
    this.active = active;
    this.events = events;
    this.date = date;

    setLayout(new BorderLayout());
    setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
    setBackground(active ? Color.WHITE : new Color(240, 240, 240));

    if (!active) return;

    // --- Day label ---
    JLabel dayLabel = new JLabel(String.valueOf(date.getDayOfMonth()));
    dayLabel.setFont(dayLabel.getFont().deriveFont(Font.BOLD));
    dayLabel.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));

    add(dayLabel, BorderLayout.NORTH);

    // --- Events panel inside a scroll pane ---
    JPanel eventsPanel = new JPanel();
    eventsPanel.setLayout(new BoxLayout(eventsPanel, BoxLayout.Y_AXIS));
    eventsPanel.setOpaque(false);

    for (Event event : events) {
      JLabel eventLabel = new JLabel("• " + event.subject());
      eventLabel.setFont(eventLabel.getFont().deriveFont(11f));
      eventLabel.setBorder(BorderFactory.createEmptyBorder(0, 6, 2, 6));
      eventsPanel.add(eventLabel);
    }

    JScrollPane scrollPane = new JScrollPane(eventsPanel);
    scrollPane.setBorder(null);
    scrollPane.getVerticalScrollBar().setUnitIncrement(12);
    scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

    add(scrollPane, BorderLayout.CENTER);
  }
}

