package calendar.view.gui.v1.components;

import calendar.controller.gui.ControllerEventBus;
import calendar.view.gui.v1.ViewEventBus;
import calendar.view.gui.v1.events.ActiveCalendarChangedEvent;
import calendar.view.gui.v1.events.CreateCalendarRequestEvent;
import calendar.view.gui.v1.events.CreateEventRequestEvent;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.SpinnerDateModel;
import javax.swing.JComponent;

public class Footer extends JPanel {

  private final ViewEventBus viewEventBus;
  private final ControllerEventBus controllerEventBus;

  private final JButton createEventButton;
  private final JButton createCalendarButton;
  private final JComboBox<String> calendarDropdown;

  public Footer(ViewEventBus viewEventBus, ControllerEventBus controllerEventBus) {
    super(new BorderLayout());

    this.viewEventBus = viewEventBus;
    this.controllerEventBus = controllerEventBus;

    // Left side: Create buttons
    JPanel leftButtonsPanel = new JPanel();
    leftButtonsPanel.setLayout(new BoxLayout(leftButtonsPanel, BoxLayout.X_AXIS));

    createEventButton = new JButton("Create Event");
    createCalendarButton = new JButton("Create Calendar");

    leftButtonsPanel.add(createEventButton);
    leftButtonsPanel.add(Box.createHorizontalStrut(8));
    leftButtonsPanel.add(createCalendarButton);

    // Right side: calendar dropdown
    JPanel rightPanel = new JPanel();
    rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.X_AXIS));

    calendarDropdown = new JComboBox<>();
    calendarDropdown.addItem(formatCalendarLabel("default", ZoneId.systemDefault()));

    // Fix width so long names don't stretch UI
    Dimension pref = new Dimension(220, calendarDropdown.getPreferredSize().height);
    calendarDropdown.setPreferredSize(pref);
    calendarDropdown.setMaximumSize(pref);

    // Renderer that truncates with ...
    calendarDropdown.setRenderer(createEllipsisRenderer(22));

    rightPanel.add(calendarDropdown);

    add(leftButtonsPanel, BorderLayout.WEST);
    add(rightPanel, BorderLayout.EAST);

    // Wire interactions
    createEventButton.addActionListener(e -> openCreateEventDialog());
    createCalendarButton.addActionListener(e -> openCreateCalendarDialog());
    calendarDropdown.addActionListener(e -> handleCalendarSelectionChanged());
  }

  private void openCreateEventDialog() {

    JTextField subjectField = new JTextField(20);

    // Multi-line description
    JTextArea descriptionArea = new JTextArea(4, 20);
    descriptionArea.setLineWrap(true);
    descriptionArea.setWrapStyleWord(true);
    JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
    descriptionScroll.setPreferredSize(new Dimension(300, 80));

    ZoneId zoneId = ZoneId.systemDefault();
    ZonedDateTime nowZdt = ZonedDateTime.now(zoneId);

    // Start date picker
    Date initialDate = Date.from(nowZdt.toInstant());
    SpinnerDateModel startDateModel = new SpinnerDateModel(initialDate, null, null, Calendar.DAY_OF_MONTH);
    JSpinner startDateSpinner = new JSpinner(startDateModel);
    startDateSpinner.setEditor(new JSpinner.DateEditor(startDateSpinner, "yyyy-MM-dd"));

    // End date picker
    SpinnerDateModel endDateModel = new SpinnerDateModel(initialDate, null, null, Calendar.DAY_OF_MONTH);
    JSpinner endDateSpinner = new JSpinner(endDateModel);
    endDateSpinner.setEditor(new JSpinner.DateEditor(endDateSpinner, "yyyy-MM-dd"));

    // Hours 0–23
    Integer[] hours = new Integer[24];
    for (int i = 0; i < 24; i++) hours[i] = i;

    // Minutes 0–59
    Integer[] minutes = new Integer[60];
    for (int i = 0; i < 60; i++) minutes[i] = i;

    JComboBox<Integer> startHourBox = new JComboBox<>(hours);
    JComboBox<Integer> startMinuteBox = new JComboBox<>(minutes);

    JComboBox<Integer> endHourBox = new JComboBox<>(hours);
    JComboBox<Integer> endMinuteBox = new JComboBox<>(minutes);

    startHourBox.setSelectedItem(nowZdt.getHour());
    startMinuteBox.setSelectedItem(nowZdt.getMinute());

    endHourBox.setSelectedItem((nowZdt.getHour() + 1) % 24);
    endMinuteBox.setSelectedItem(nowZdt.getMinute());

    JPanel startTimePanel = new JPanel();
    startTimePanel.add(startHourBox);
    startTimePanel.add(new JLabel(":"));
    startTimePanel.add(startMinuteBox);

    JPanel endTimePanel = new JPanel();
    endTimePanel.add(endHourBox);
    endTimePanel.add(new JLabel(":"));
    endTimePanel.add(endMinuteBox);

    // All-day toggle
    JToggleButton allDayToggle = new JToggleButton("All-day event");

    Runnable updateEnabledState = () -> {
      boolean allDay = allDayToggle.isSelected();
      startHourBox.setEnabled(!allDay);
      startMinuteBox.setEnabled(!allDay);
      endHourBox.setEnabled(!allDay);
      endMinuteBox.setEnabled(!allDay);
      endDateSpinner.setEnabled(!allDay);
    };
    allDayToggle.addActionListener(e -> updateEnabledState.run());
    updateEnabledState.run();

    // Layout using BoxLayout
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

    java.util.function.Consumer<Component> left = c -> {
      if (c instanceof JComponent) {
        ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
      }
    };

    panelAdd(panel, left, new JLabel("Subject:"), subjectField);
    panelAdd(panel, left, new JLabel("Description (optional):"), descriptionScroll);
    panelAdd(panel, left, allDayToggle);
    panelAdd(panel, left, new JLabel("Start date:"), startDateSpinner);
    panelAdd(panel, left, new JLabel("End date:"), endDateSpinner);
    panelAdd(panel, left, new JLabel("Start time (HH:MM):"), startTimePanel);
    panelAdd(panel, left, new JLabel("End time (HH:MM):"), endTimePanel);

    int result = JOptionPane.showConfirmDialog(
        this,
        panel,
        "Create Event",
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE
    );
    if (result != JOptionPane.OK_OPTION) return;

    String subject = subjectField.getText().trim();
    if (subject.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Subject cannot be empty.", "Invalid input", JOptionPane.ERROR_MESSAGE);
      return;
    }

    String description = descriptionArea.getText().trim();
    if (description.isEmpty()) description = null;

    Date startDate = (Date) startDateSpinner.getValue();
    LocalDate startLocalDate = startDate.toInstant().atZone(zoneId).toLocalDate();

    LocalDateTime startLdt;
    LocalDateTime endLdt;

    if (allDayToggle.isSelected()) {
      startLdt = LocalDateTime.of(startLocalDate, LocalTime.of(8, 0));
      endLdt = LocalDateTime.of(startLocalDate, LocalTime.of(17, 0));
    } else {
      Date endDate = (Date) endDateSpinner.getValue();
      LocalDate endLocalDate = endDate.toInstant().atZone(zoneId).toLocalDate();

      int sh = (Integer) startHourBox.getSelectedItem();
      int sm = (Integer) startMinuteBox.getSelectedItem();
      int eh = (Integer) endHourBox.getSelectedItem();
      int em = (Integer) endMinuteBox.getSelectedItem();

      startLdt = LocalDateTime.of(startLocalDate, LocalTime.of(sh, sm));
      endLdt = LocalDateTime.of(endLocalDate, LocalTime.of(eh, em));

      if (!endLdt.isAfter(startLdt)) {
        JOptionPane.showMessageDialog(this, "End time/date must be after start.", "Invalid input", JOptionPane.ERROR_MESSAGE);
        return;
      }
    }

    viewEventBus.publish(new CreateEventRequestEvent(
        subject,
        description,
        startLdt.atZone(zoneId),
        endLdt.atZone(zoneId)
    ));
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
    if (result != JOptionPane.OK_OPTION) return;

    String name = nameField.getText().trim();
    if (name.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Calendar name cannot be empty.", "Invalid input", JOptionPane.ERROR_MESSAGE);
      return;
    }

    String zoneIdString = (String) zoneCombo.getSelectedItem();
    if (zoneIdString == null) return;

    ZoneId zoneId = ZoneId.of(zoneIdString);

    viewEventBus.publish(new CreateCalendarRequestEvent(name, zoneId));

    String label = formatCalendarLabel(name, zoneId);
    calendarDropdown.addItem(label);
    calendarDropdown.setSelectedItem(label);
  }

  private void handleCalendarSelectionChanged() {
    Object sel = calendarDropdown.getSelectedItem();
    if (sel == null) return;

    String label = sel.toString();
    int idx = label.lastIndexOf(" (");
    String name = (idx > 0) ? label.substring(0, idx) : label;

    viewEventBus.publish(new ActiveCalendarChangedEvent(name));
  }

  private static String formatCalendarLabel(String name, ZoneId zoneId) {
    return name + " (" + zoneId + ")";
  }

  private static ListCellRenderer<? super String> createEllipsisRenderer(int maxChars) {
    return new DefaultListCellRenderer() {
      @Override
      public Component getListCellRendererComponent(
          JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {

        Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

        if (c instanceof JLabel && value != null) {
          JLabel lbl = (JLabel) c;
          String s = value.toString();
          if (s.length() > maxChars) {
            lbl.setText(s.substring(0, maxChars - 3) + "...");
          } else {
            lbl.setText(s);
          }
        }

        return c;
      }
    };
  }

  private static void panelAdd(JPanel panel, java.util.function.Consumer<Component> align, Component... comps) {
    for (Component c : comps) {
      align.accept(c);
      panel.add(c);
    }
    panel.add(Box.createVerticalStrut(4));
  }
}
