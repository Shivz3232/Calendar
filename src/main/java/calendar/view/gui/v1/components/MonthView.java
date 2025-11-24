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

  private final ViewEventBus viewEventBus;
  private final ControllerEventBus controllerEventBus;

  private final JPanel footer;
  private final JButton createEventButton;
  private final JButton createCalendarButton;
  private final JComboBox<String> calendarDropdown;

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

    viewEventBus.publish(new ChangeMonthEvent(yearMonth));

    add(this.header, BorderLayout.NORTH);
    add(this.body, BorderLayout.CENTER);

    footer = new JPanel(new BorderLayout());

    JPanel leftButtonsPanel = new JPanel();
    leftButtonsPanel.setLayout(new BoxLayout(leftButtonsPanel, BoxLayout.X_AXIS));

    createEventButton = new JButton("Create Event");
    createCalendarButton = new JButton("Create Calendar");

    leftButtonsPanel.add(createEventButton);
    leftButtonsPanel.add(Box.createHorizontalStrut(8));  // small gap
    leftButtonsPanel.add(createCalendarButton);

    JPanel rightPanel = new JPanel();
    rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.X_AXIS));

    calendarDropdown = new JComboBox<>();
    calendarDropdown.addItem(formatCalendarLabel("default", ZoneId.systemDefault()));

    rightPanel.add(calendarDropdown);

    footer.add(leftButtonsPanel, BorderLayout.WEST);
    footer.add(rightPanel, BorderLayout.EAST);

    add(footer, BorderLayout.SOUTH);

    createEventButton.addActionListener(e -> openCreateEventDialog());
    createCalendarButton.addActionListener(e -> openCreateCalendarDialog());
    calendarDropdown.addActionListener(e -> handleCalendarSelectionChanged());
  }

  private void openCreateEventDialog() {
    JTextField subjectField = new JTextField(20);
    LocalDateTime now = LocalDateTime.now();
    JTextField startField = new JTextField(now.toString());            // e.g. 2025-11-23T15:00
    JTextField endField = new JTextField(now.plusHours(1).toString()); // +1 hour

    JPanel panel = new JPanel(new GridLayout(0, 1));
    panel.add(new JLabel("Subject:"));
    panel.add(subjectField);
    panel.add(new JLabel("Start (yyyy-MM-ddTHH:mm):"));
    panel.add(startField);
    panel.add(new JLabel("End (yyyy-MM-ddTHH:mm):"));
    panel.add(endField);

    int result = JOptionPane.showConfirmDialog(
        this,
        panel,
        "Create Event",
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE
    );

    if (result != JOptionPane.OK_OPTION) {
      return; // cancelled
    }

    String subject = subjectField.getText().trim();
    if (subject.isEmpty()) {
      JOptionPane.showMessageDialog(
          this,
          "Subject cannot be empty.",
          "Invalid input",
          JOptionPane.ERROR_MESSAGE
      );
      return;
    }

    try {
      LocalDateTime startLdt = LocalDateTime.parse(startField.getText().trim());
      LocalDateTime endLdt = LocalDateTime.parse(endField.getText().trim());

      if (endLdt.isBefore(startLdt)) {
        JOptionPane.showMessageDialog(
            this,
            "End time must be after start time.",
            "Invalid input",
            JOptionPane.ERROR_MESSAGE
        );
        return;
      }

      ZoneId zoneId = ZoneId.systemDefault();
      ZonedDateTime startsAt = startLdt.atZone(zoneId);
      ZonedDateTime endsAt = endLdt.atZone(zoneId);

      // Tell controller via view event bus
      viewEventBus.publish(new CreateEventRequestEvent(subject, startsAt, endsAt));

    } catch (DateTimeParseException ex) {
      JOptionPane.showMessageDialog(
          this,
          "Invalid date/time format. Use yyyy-MM-ddTHH:mm (e.g., 2025-11-23T14:30).",
          "Invalid input",
          JOptionPane.ERROR_MESSAGE
      );
    }
  }

  private void openCreateCalendarDialog() {
    JTextField nameField = new JTextField(20);

    String[] zoneIds = ZoneId.getAvailableZoneIds().stream()
        .sorted()
        .toArray(String[]::new);

    JComboBox<String> zoneCombo = new JComboBox<>(zoneIds);
    zoneCombo.setSelectedItem(ZoneId.systemDefault().getId());

    JPanel panel = new JPanel(new GridLayout(0, 1));
    panel.add(new JLabel("Calendar name:"));
    panel.add(nameField);
    panel.add(new JLabel("Timezone:"));
    panel.add(zoneCombo);

    int result = JOptionPane.showConfirmDialog(
        this,
        panel,
        "Create Calendar",
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE
    );

    if (result != JOptionPane.OK_OPTION) {
      return;
    }

    String name = nameField.getText().trim();
    if (name.isEmpty()) {
      JOptionPane.showMessageDialog(
          this,
          "Calendar name cannot be empty.",
          "Invalid input",
          JOptionPane.ERROR_MESSAGE
      );
      return;
    }

    String zoneIdString = (String) zoneCombo.getSelectedItem();
    if (zoneIdString == null) {
      return;
    }

    ZoneId zoneId = ZoneId.of(zoneIdString);

    // Inform controller via event bus
    viewEventBus.publish(new CreateCalendarRequestEvent(name, zoneId));

    // Update dropdown on view side
    String label = formatCalendarLabel(name, zoneId);
    calendarDropdown.addItem(label);
    calendarDropdown.setSelectedItem(label);
  }

  private void handleCalendarSelectionChanged() {
    Object selected = calendarDropdown.getSelectedItem();
    if (selected == null) {
      return;
    }

    String label = selected.toString();
    int idx = label.lastIndexOf(" (");
    String name = (idx > 0) ? label.substring(0, idx) : label;

    viewEventBus.publish(new ActiveCalendarChangedEvent(name));
  }

  private static String formatCalendarLabel(String name, ZoneId zoneId) {
    return name + " (" + zoneId + ")";
  }
}
