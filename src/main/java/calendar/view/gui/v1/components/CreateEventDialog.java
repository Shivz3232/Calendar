package calendar.view.gui.v1.components;

import calendar.view.gui.v1.ViewEventBus;
import calendar.view.gui.v1.events.CreateEventRequestEvent;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;

public class CreateEventDialog {

  private CreateEventDialog() {
    // utility class
  }

  public static void showCreateEventDialog(Component parent, ViewEventBus viewEventBus) {
    JTextField subjectField = new JTextField(20);

    // Bigger multi-line description
    JTextArea descriptionArea = new JTextArea(5, 25);
    descriptionArea.setLineWrap(true);
    descriptionArea.setWrapStyleWord(true);
    JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
    descriptionScroll.setPreferredSize(new Dimension(380, 110));

    // Prevent subject and description from stretching vertically
    Dimension subjectPref = subjectField.getPreferredSize();
    subjectField.setMaximumSize(new Dimension(Integer.MAX_VALUE, subjectPref.height));

    Dimension descPref = descriptionScroll.getPreferredSize();
    descriptionScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, descPref.height));

    ZoneId zoneId = ZoneId.systemDefault();
    ZonedDateTime nowZdt = ZonedDateTime.now(zoneId);

    // Start date picker
    Date initialDate = Date.from(nowZdt.toInstant());
    SpinnerDateModel startDateModel =
        new SpinnerDateModel(initialDate, null, null, Calendar.DAY_OF_MONTH);
    JSpinner startDateSpinner = new JSpinner(startDateModel);
    startDateSpinner.setEditor(new JSpinner.DateEditor(startDateSpinner, "yyyy-MM-dd"));

    // End date picker
    SpinnerDateModel endDateModel =
        new SpinnerDateModel(initialDate, null, null, Calendar.DAY_OF_MONTH);
    JSpinner endDateSpinner = new JSpinner(endDateModel);
    endDateSpinner.setEditor(new JSpinner.DateEditor(endDateSpinner, "yyyy-MM-dd"));

    // Hours 0–23
    Integer[] hours = new Integer[24];
    for (int i = 0; i < 24; i++) {
      hours[i] = i;
    }

    // Minutes 0–59
    Integer[] minutes = new Integer[60];
    for (int i = 0; i < 60; i++) {
      minutes[i] = i;
    }

    JComboBox<Integer> startHourBox = new JComboBox<>(hours);
    JComboBox<Integer> startMinuteBox = new JComboBox<>(minutes);
    JComboBox<Integer> endHourBox = new JComboBox<>(hours);
    JComboBox<Integer> endMinuteBox = new JComboBox<>(minutes);

    // Pad minutes with leading zero when displayed
    configureMinuteCombo(startMinuteBox);
    configureMinuteCombo(endMinuteBox);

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

    // All-day checkbox
    JCheckBox allDayCheckBox = new JCheckBox("All-day event");

    Runnable updateAllDayState = () -> {
      boolean allDay = allDayCheckBox.isSelected();
      startHourBox.setEnabled(!allDay);
      startMinuteBox.setEnabled(!allDay);
      endHourBox.setEnabled(!allDay);
      endMinuteBox.setEnabled(!allDay);
      endDateSpinner.setEnabled(!allDay);
    };
    allDayCheckBox.addActionListener(e -> updateAllDayState.run());
    updateAllDayState.run();

    // Repeating event checkbox
    JCheckBox repeatingCheckBox = new JCheckBox("Repeating event");

    // Recurrence panel (initially hidden)
    JPanel recurrencePanel = new JPanel();
    recurrencePanel.setLayout(new BoxLayout(recurrencePanel, BoxLayout.Y_AXIS));

    // --- "Repeats on" section ---
    JLabel repeatsOnLabel = new JLabel("Repeats on:");
    repeatsOnLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

    JPanel weekdaysPanel = new JPanel(); // FlowLayout centers its contents

    Map<JCheckBox, DayOfWeek> dayMap = new HashMap<>();
    JCheckBox mBox = new JCheckBox("M");
    JCheckBox tBox = new JCheckBox("T");
    JCheckBox wBox = new JCheckBox("W");
    JCheckBox rBox = new JCheckBox("R");
    JCheckBox fBox = new JCheckBox("F");
    JCheckBox sBox = new JCheckBox("S");
    JCheckBox uBox = new JCheckBox("U");

    dayMap.put(mBox, DayOfWeek.MONDAY);
    dayMap.put(tBox, DayOfWeek.TUESDAY);
    dayMap.put(wBox, DayOfWeek.WEDNESDAY);
    dayMap.put(rBox, DayOfWeek.THURSDAY);
    dayMap.put(fBox, DayOfWeek.FRIDAY);
    dayMap.put(sBox, DayOfWeek.SATURDAY);
    dayMap.put(uBox, DayOfWeek.SUNDAY);

    weekdaysPanel.add(mBox);
    weekdaysPanel.add(tBox);
    weekdaysPanel.add(wBox);
    weekdaysPanel.add(rBox);
    weekdaysPanel.add(fBox);
    weekdaysPanel.add(sBox);
    weekdaysPanel.add(uBox);

    // --- "Repeats" header ---
    JLabel repeatsLabel = new JLabel("Repeats:");
    repeatsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

    // For N times
    JRadioButton forCountRadio = new JRadioButton("For");
    JTextField countField = new JTextField(4);
    JLabel timesLabel = new JLabel("times");

    // Until date
    JRadioButton untilDateRadio = new JRadioButton("Until");
    SpinnerDateModel untilDateModel =
        new SpinnerDateModel(initialDate, null, null, Calendar.DAY_OF_MONTH);
    JSpinner untilDateSpinner = new JSpinner(untilDateModel);
    untilDateSpinner.setEditor(new JSpinner.DateEditor(untilDateSpinner, "yyyy-MM-dd"));

    // Group radio buttons: only one at a time
    ButtonGroup repeatGroup = new ButtonGroup();
    repeatGroup.add(forCountRadio);
    repeatGroup.add(untilDateRadio);
    forCountRadio.setSelected(true);
    countField.setEnabled(true);
    untilDateSpinner.setEnabled(false);

    forCountRadio.addActionListener(e -> {
      countField.setEnabled(true);
      untilDateSpinner.setEnabled(false);
    });

    untilDateRadio.addActionListener(e -> {
      countField.setEnabled(false);
      untilDateSpinner.setEnabled(true);
    });

    // Panel to align "For" and "Until" vertically using GridBagLayout
    JPanel repeatsOptionsPanel = new JPanel(new GridBagLayout());
    GridBagConstraints gc = new GridBagConstraints();
    gc.gridx = 0;
    gc.gridy = 0;
    gc.anchor = GridBagConstraints.WEST;
    gc.insets = new java.awt.Insets(2, 0, 2, 4);
    repeatsOptionsPanel.add(forCountRadio, gc);

    gc.gridx = 1;
    repeatsOptionsPanel.add(countField, gc);

    gc.gridx = 2;
    repeatsOptionsPanel.add(timesLabel, gc);

    gc.gridx = 0;
    gc.gridy = 1;
    repeatsOptionsPanel.add(untilDateRadio, gc);

    gc.gridx = 1;
    repeatsOptionsPanel.add(untilDateSpinner, gc);

    // Assemble recurrencePanel
    recurrencePanel.add(repeatsOnLabel);
    recurrencePanel.add(weekdaysPanel);
    recurrencePanel.add(Box.createVerticalStrut(6));
    recurrencePanel.add(repeatsLabel);
    recurrencePanel.add(repeatsOptionsPanel);

    recurrencePanel.setVisible(false);

    repeatingCheckBox.addActionListener(e -> {
      recurrencePanel.setVisible(repeatingCheckBox.isSelected());
      recurrencePanel.revalidate();
      recurrencePanel.repaint();
    });

    // Main panel with BoxLayout
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    // High enough that showing recurrence won't shrink subject/description
    panel.setPreferredSize(new Dimension(480, 520));

    java.util.function.Consumer<Component> alignLeft = c -> {
      if (c instanceof JComponent) {
        ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
      }
    };

    addLabeled(panel, alignLeft, "Subject:", subjectField);
    addLabeled(panel, alignLeft, "Description (optional):", descriptionScroll);

    alignLeft.accept(allDayCheckBox);
    panel.add(allDayCheckBox);
    panel.add(Box.createVerticalStrut(4));

    addLabeled(panel, alignLeft, "Start date:", startDateSpinner);
    addLabeled(panel, alignLeft, "End date:", endDateSpinner);
    addLabeled(panel, alignLeft, "Start time (HH:MM):", startTimePanel);
    addLabeled(panel, alignLeft, "End time (HH:MM):", endTimePanel);

    alignLeft.accept(repeatingCheckBox);
    panel.add(repeatingCheckBox);
    panel.add(Box.createVerticalStrut(4));

    alignLeft.accept(recurrencePanel);
    panel.add(recurrencePanel);

    int result = JOptionPane.showConfirmDialog(
        parent,
        panel,
        "Create Event",
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE
    );

    if (result != JOptionPane.OK_OPTION) {
      return;
    }

    String subject = subjectField.getText().trim();
    if (subject.isEmpty()) {
      JOptionPane.showMessageDialog(
          parent,
          "Subject cannot be empty.",
          "Invalid input",
          JOptionPane.ERROR_MESSAGE
      );
      return;
    }

    String description = descriptionArea.getText().trim();
    if (description.isEmpty()) {
      description = null;
    }

    // Build base start/end date-times
    Date startDate = (Date) startDateSpinner.getValue();
    LocalDate startLocalDate = startDate.toInstant().atZone(zoneId).toLocalDate();

    LocalDateTime startLdt;
    LocalDateTime endLdt;

    if (allDayCheckBox.isSelected()) {
      // All day: fixed 08:00–17:00 on start date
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
        JOptionPane.showMessageDialog(
            parent,
            "End date/time must be after start date/time.",
            "Invalid input",
            JOptionPane.ERROR_MESSAGE
        );
        return;
      }
    }

    ZonedDateTime startsAt = startLdt.atZone(zoneId);
    ZonedDateTime endsAt = endLdt.atZone(zoneId);

    // Recurrence info
    boolean recurring = repeatingCheckBox.isSelected();
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    Integer repetition = null;
    LocalDate repeatUntil = null;

    if (recurring) {
      // Collect selected weekdays
      for (Map.Entry<JCheckBox, DayOfWeek> entry : dayMap.entrySet()) {
        if (entry.getKey().isSelected()) {
          weekdays.add(entry.getValue());
        }
      }

      if (weekdays.isEmpty()) {
        JOptionPane.showMessageDialog(
            parent,
            "Select at least one weekday under 'Repeats on'.",
            "Invalid input",
            JOptionPane.ERROR_MESSAGE
        );
        return;
      }

      if (forCountRadio.isSelected()) {
        String text = countField.getText().trim();
        int count;
        try {
          count = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
          JOptionPane.showMessageDialog(
              parent,
              "Enter a valid whole number for repetition count.",
              "Invalid input",
              JOptionPane.ERROR_MESSAGE
          );
          return;
        }
        if (count <= 0) {
          JOptionPane.showMessageDialog(
              parent,
              "Repetition count must be a positive number.",
              "Invalid input",
              JOptionPane.ERROR_MESSAGE
          );
          return;
        }
        repetition = count;
      } else if (untilDateRadio.isSelected()) {
        Date untilDate = (Date) untilDateSpinner.getValue();
        repeatUntil = untilDate.toInstant().atZone(zoneId).toLocalDate();
      } else {
        JOptionPane.showMessageDialog(
            parent,
            "Choose a recurrence mode: 'For N times' or 'Until date'.",
            "Invalid input",
            JOptionPane.ERROR_MESSAGE
        );
        return;
      }
    }

    // Publish event to controller
    viewEventBus.publish(
        new CreateEventRequestEvent(
            subject,
            description,
            startsAt,
            endsAt,
            recurring,
            weekdays,
            repetition,
            repeatUntil
        )
    );
  }

  private static void addLabeled(
      JPanel panel,
      java.util.function.Consumer<Component> alignLeft,
      String labelText,
      Component field) {

    JLabel label = new JLabel(labelText);
    alignLeft.accept(label);
    alignLeft.accept(field);

    panel.add(label);
    panel.add(field);
    panel.add(Box.createVerticalStrut(4));
  }

  /**
   * Configure a minute combo to render values as 2-digit strings (e.g. 01, 09, 30).
   */
  private static void configureMinuteCombo(JComboBox<Integer> combo) {
    combo.setRenderer(new DefaultListCellRenderer() {
      @Override
      public Component getListCellRendererComponent(
          JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {

        Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        if (c instanceof JLabel && value instanceof Integer) {
          JLabel lbl = (JLabel) c;
          int v = (Integer) value;
          lbl.setText(String.format("%02d", v));
        }
        return c;
      }
    });
  }
}
