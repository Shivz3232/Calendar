package calendar.view.gui.v1.components;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.events.CreateEventRequestEventFailed;
import calendar.controller.gui.events.CreateEventRequestEventSuccessful;
import calendar.util.EventListener;
import calendar.view.gui.v1.ViewEventBus;
import calendar.view.gui.v1.events.CreateEventRequestEvent;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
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
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;

/**
 * Modal dialog for creating (single or recurring) events.
 */
public class CreateEventDialog extends JDialog {

  private final ControllerEventBus controllerEventBus;
  private final ViewEventBus viewEventBus;

  private final EventListener<CreateEventRequestEventSuccessful> successListener;
  private final EventListener<CreateEventRequestEventFailed> failureListener;

  private JTextField subjectField;
  private JTextArea descriptionArea;
  private JScrollPane descriptionScroll;

  private JSpinner startDateSpinner;
  private JSpinner endDateSpinner;

  private JComboBox<Integer> startHourBox;
  private JComboBox<Integer> startMinuteBox;
  private JComboBox<Integer> endHourBox;
  private JComboBox<Integer> endMinuteBox;

  private JCheckBox allDayCheckBox;
  private JCheckBox repeatingCheckBox;

  private Map<JCheckBox, DayOfWeek> weekdayMap;

  private JRadioButton forCountRadio;
  private JTextField countField;
  private JRadioButton untilDateRadio;
  private JSpinner untilDateSpinner;

  /**
   * Constructor for CreateEventDialog.
   *
   * @param parent             parent
   * @param controllerEventBus controllerEventBus
   * @param viewEventBus       viewEventBus
   */
  public CreateEventDialog(Window parent,
                           ControllerEventBus controllerEventBus,
                           ViewEventBus viewEventBus) {
    super(parent, "Create Event", ModalityType.APPLICATION_MODAL);
    this.controllerEventBus = controllerEventBus;
    this.viewEventBus = viewEventBus;

    this.successListener = this::handleSuccess;
    this.failureListener = this::handleFailure;

    controllerEventBus.subscribe(CreateEventRequestEventSuccessful.class, successListener);
    controllerEventBus.subscribe(CreateEventRequestEventFailed.class, failureListener);

    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    setResizable(false);

    buildui();

    pack();
    setLocationRelativeTo(parent);
  }

  @Override
  public void dispose() {
    controllerEventBus.unsubscribe(CreateEventRequestEventSuccessful.class, successListener);
    controllerEventBus.unsubscribe(CreateEventRequestEventFailed.class, failureListener);
    super.dispose();
  }

  private void handleSuccess(CreateEventRequestEventSuccessful e) {
    dispose();
  }

  private void handleFailure(CreateEventRequestEventFailed e) {
    FailureDialog.show(this, e.message);
  }


  private void buildui() {

    subjectField = new JTextField(25);
    Dimension subjectPref = subjectField.getPreferredSize();
    subjectField.setMaximumSize(new Dimension(Integer.MAX_VALUE, subjectPref.height));

    descriptionArea = new JTextArea(5, 25);
    descriptionArea.setLineWrap(true);
    descriptionArea.setWrapStyleWord(true);

    descriptionScroll = new JScrollPane(descriptionArea);
    descriptionScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

    Dimension subjectSize = subjectField.getPreferredSize();
    descriptionScroll.setPreferredSize(new Dimension(subjectSize.width, 150));
    descriptionScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

    ZoneId zoneId = ZoneId.systemDefault();

    ZonedDateTime now = ZonedDateTime.now(zoneId);

    Date initial = Date.from(now.toInstant());

    startDateSpinner = new JSpinner(
        new SpinnerDateModel(initial, null, null, Calendar.DAY_OF_MONTH));
    startDateSpinner.setEditor(new JSpinner.DateEditor(startDateSpinner, "yyyy-MM-dd"));

    endDateSpinner = new JSpinner(
        new SpinnerDateModel(initial, null, null, Calendar.DAY_OF_MONTH));
    endDateSpinner.setEditor(new JSpinner.DateEditor(endDateSpinner, "yyyy-MM-dd"));

    Integer[] hours = new Integer[24];
    for (int i = 0; i < 24; i++) {
      hours[i] = i;
    }

    Integer[] minutes = new Integer[60];
    for (int i = 0; i < 60; i++) {
      minutes[i] = i;
    }

    startHourBox = new JComboBox<>(hours);
    startMinuteBox = new JComboBox<>(minutes);
    endHourBox = new JComboBox<>(hours);
    endMinuteBox = new JComboBox<>(minutes);

    padTwoDigits(startHourBox);
    padTwoDigits(endHourBox);
    padTwoDigits(startMinuteBox);
    padTwoDigits(endMinuteBox);

    startHourBox.setSelectedItem(now.getHour());
    startMinuteBox.setSelectedItem(now.getMinute());
    endHourBox.setSelectedItem((now.getHour() + 1) % 24);
    endMinuteBox.setSelectedItem(now.getMinute());

    JPanel startTimePanel = new JPanel();
    startTimePanel.add(startHourBox);
    startTimePanel.add(new JLabel(":"));
    startTimePanel.add(startMinuteBox);

    JPanel endTimePanel = new JPanel();
    endTimePanel.add(endHourBox);
    endTimePanel.add(new JLabel(":"));
    endTimePanel.add(endMinuteBox);

    allDayCheckBox = new JCheckBox("All-day event");
    allDayCheckBox.addActionListener(e -> updateAllDayState());
    updateAllDayState();


    repeatingCheckBox = new JCheckBox("Repeating event");
    JPanel recurrencePanel = buildRecurrencePanel();
    recurrencePanel.setVisible(false);

    repeatingCheckBox.addActionListener(e -> {
      recurrencePanel.setVisible(repeatingCheckBox.isSelected());
      recurrencePanel.revalidate();
      recurrencePanel.repaint();
      pack();
    });

    JPanel main = new JPanel();
    main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
    main.setPreferredSize(new Dimension(520, 560));

    addField(main, "Subject:", subjectField);
    addField(main, "Description (optional):", descriptionScroll);

    addLeft(main, allDayCheckBox);
    addField(main, "Start date:", startDateSpinner);
    addField(main, "End date:", endDateSpinner);
    addField(main, "Start time (HH:MM):", startTimePanel);
    addField(main, "End time (HH:MM):", endTimePanel);

    addLeft(main, repeatingCheckBox);
    addLeft(main, recurrencePanel);

    JPanel padded = new JPanel(new BorderLayout());
    padded.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    padded.add(main, BorderLayout.CENTER);
    padded.add(buildButtons(), BorderLayout.SOUTH);

    getContentPane().setLayout(new BorderLayout());
    getContentPane().add(padded, BorderLayout.CENTER);
  }

  private JPanel buildRecurrencePanel() {
    JPanel rec = new JPanel();
    rec.setLayout(new BoxLayout(rec, BoxLayout.Y_AXIS));

    JLabel repeatsOnLabel = new JLabel("Repeats on:");
    repeatsOnLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

    weekdayMap = new HashMap<>();

    JCheckBox mon = new JCheckBox("Mon");
    JCheckBox tue = new JCheckBox("Tue");
    JCheckBox wed = new JCheckBox("Wed");
    JCheckBox thu = new JCheckBox("Thu");
    JCheckBox fri = new JCheckBox("Fri");
    JCheckBox sat = new JCheckBox("Sat");
    JCheckBox sun = new JCheckBox("Sun");

    weekdayMap.put(mon, DayOfWeek.MONDAY);
    weekdayMap.put(tue, DayOfWeek.TUESDAY);
    weekdayMap.put(wed, DayOfWeek.WEDNESDAY);
    weekdayMap.put(thu, DayOfWeek.THURSDAY);
    weekdayMap.put(fri, DayOfWeek.FRIDAY);
    weekdayMap.put(sat, DayOfWeek.SATURDAY);
    weekdayMap.put(sun, DayOfWeek.SUNDAY);

    JPanel daysPanel = new JPanel();

    daysPanel.add(mon);
    daysPanel.add(tue);
    daysPanel.add(wed);
    daysPanel.add(thu);
    daysPanel.add(fri);
    daysPanel.add(sat);
    daysPanel.add(sun);

    JLabel repeatsLabel = new JLabel("Repeats:");
    repeatsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

    forCountRadio = new JRadioButton("For");
    countField = new JTextField(4);

    untilDateRadio = new JRadioButton("Until");
    untilDateSpinner = new JSpinner(
        new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
    untilDateSpinner.setEditor(new JSpinner.DateEditor(untilDateSpinner, "yyyy-MM-dd"));

    ButtonGroup group = new ButtonGroup();
    group.add(forCountRadio);
    group.add(untilDateRadio);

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


    GridBagConstraints gc = new GridBagConstraints();

    gc.gridx = 0;
    gc.gridy = 0;
    gc.anchor = GridBagConstraints.WEST;
    gc.insets = new Insets(2, 0, 2, 4);

    JPanel optionsPanel = new JPanel(new GridBagLayout());
    optionsPanel.add(forCountRadio, gc);

    gc.gridx = 1;
    optionsPanel.add(countField, gc);

    gc.gridx = 2;
    JLabel timesLabel = new JLabel("times");
    optionsPanel.add(timesLabel, gc);

    gc.gridx = 0;
    gc.gridy = 1;
    gc.insets = new Insets(2, 0, 2, 4);
    optionsPanel.add(untilDateRadio, gc);

    gc.gridx = 1;
    optionsPanel.add(untilDateSpinner, gc);

    rec.add(repeatsOnLabel);
    rec.add(daysPanel);
    rec.add(Box.createVerticalStrut(6));
    rec.add(repeatsLabel);
    rec.add(optionsPanel);

    return rec;
  }

  private void addField(JPanel panel, String label, Component field) {
    JLabel l = new JLabel(label);
    ((JComponent) l).setAlignmentX(Component.LEFT_ALIGNMENT);
    if (field instanceof JComponent) {
      ((JComponent) field).setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    panel.add(l);
    panel.add(field);
    panel.add(Box.createVerticalStrut(4));
  }

  private void addLeft(JPanel panel, JComponent c) {
    c.setAlignmentX(Component.LEFT_ALIGNMENT);
    panel.add(c);
    panel.add(Box.createVerticalStrut(4));
  }

  private JPanel buildButtons() {
    JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    JButton cancel = new JButton("Cancel");
    JButton create = new JButton("Create");

    cancel.addActionListener(e -> dispose());
    create.addActionListener(e -> doCreate());

    p.add(cancel);
    p.add(create);
    return p;
  }

  /**
   * Renderer that displays integer values as two-digit strings (e.g., 03, 12).
   */
  private void padTwoDigits(JComboBox<Integer> combo) {
    combo.setRenderer(new DefaultListCellRenderer() {
      @Override
      public Component getListCellRendererComponent(JList<?> list, Object value,
                                                    int index, boolean isSelected,
                                                    boolean cellHasFocus) {
        JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected,
            cellHasFocus);
        if (value instanceof Integer) {
          lbl.setText(String.format("%02d", (Integer) value));
        }
        return lbl;
      }
    });
  }

  private void updateAllDayState() {
    boolean allDay = allDayCheckBox.isSelected();
    startHourBox.setEnabled(!allDay);
    startMinuteBox.setEnabled(!allDay);
    endHourBox.setEnabled(!allDay);
    endMinuteBox.setEnabled(!allDay);
    endDateSpinner.setEnabled(!allDay);
  }

  private void doCreate() {
    ZoneId zoneId = ZoneId.systemDefault();

    String subject = subjectField.getText().trim();
    if (subject.isEmpty()) {
      FailureDialog.show(this, "Subject cannot be empty.");
      return;
    }

    String description = descriptionArea.getText().trim();
    if (description.isEmpty()) {
      description = null;
    }

    Date sd = (Date) startDateSpinner.getValue();
    Date ed = (Date) endDateSpinner.getValue();

    LocalDate startDate = sd.toInstant().atZone(zoneId).toLocalDate();
    LocalDate endDate = ed.toInstant().atZone(zoneId).toLocalDate();

    LocalDateTime startLdt;
    LocalDateTime endLdt;

    if (allDayCheckBox.isSelected()) {
      startLdt = LocalDateTime.of(startDate, LocalTime.of(8, 0));
      endLdt = LocalDateTime.of(startDate, LocalTime.of(17, 0));
    } else {
      int sh = (Integer) startHourBox.getSelectedItem();
      int sm = (Integer) startMinuteBox.getSelectedItem();
      int eh = (Integer) endHourBox.getSelectedItem();
      int em = (Integer) endMinuteBox.getSelectedItem();

      startLdt = LocalDateTime.of(startDate, LocalTime.of(sh, sm));
      endLdt = LocalDateTime.of(endDate, LocalTime.of(eh, em));

      if (!endLdt.isAfter(startLdt)) {
        FailureDialog.show(this, "End date/time must be after start date/time.");
        return;
      }
    }

    ZonedDateTime startsAt = startLdt.atZone(zoneId);
    ZonedDateTime endsAt = endLdt.atZone(zoneId);

    boolean recurring = repeatingCheckBox.isSelected();
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    Integer repetition = null;
    LocalDate repeatUntil = null;

    if (recurring) {
      for (Map.Entry<JCheckBox, DayOfWeek> e : weekdayMap.entrySet()) {
        if (e.getKey().isSelected()) {
          weekdays.add(e.getValue());
        }
      }
      if (weekdays.isEmpty()) {
        FailureDialog.show(this, "Select at least one weekday.");
        return;
      }

      if (forCountRadio.isSelected()) {
        String txt = countField.getText().trim();
        int count;
        try {
          count = Integer.parseInt(txt);
        } catch (NumberFormatException ex) {
          FailureDialog.show(this, "Enter a valid whole number for repetition count.");
          return;
        }
        if (count <= 0) {
          FailureDialog.show(this, "Repetition count must be positive.");
          return;
        }
        repetition = count;
      } else if (untilDateRadio.isSelected()) {
        Date u = (Date) untilDateSpinner.getValue();
        repeatUntil = u.toInstant().atZone(zoneId).toLocalDate();
      } else {
        FailureDialog.show(this, "Choose a recurrence mode: For N times or Until date.");
        return;
      }
    }

    viewEventBus.publish(new CreateEventRequestEvent(
        subject,
        description,
        startsAt,
        endsAt,
        recurring,
        weekdays,
        repetition,
        repeatUntil
    ));
  }
}
