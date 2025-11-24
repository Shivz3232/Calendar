package calendar.view.gui.v1.components;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.events.EditEventFailed;
import calendar.controller.gui.events.EditEventSuccessful;
import calendar.model.Event;
import calendar.model.EventV1Dto;
import calendar.model.Location;
import calendar.model.Status;
import calendar.view.gui.v1.ViewEventBus;
import calendar.view.gui.v1.events.EditEventEvent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;

/**
 * This class represents the component used to display all the controls related to editing a
 * calendar event.
 */
public class EditEventDialog extends JDialog {
  private final int maxDialogWidth = 350;
  private final int maxDialogHeight = 550;

  private final Event originalEvent;
  private boolean confirmed = false;

  private JTextField subjectField;
  private JTextArea descriptionArea;
  private JSpinner startSpinner;
  private JSpinner endSpinner;
  private JRadioButton thisEventBtn;
  private JRadioButton thisAndFutureBtn;
  private JRadioButton wholeSeriesBtn;
  private JRadioButton physicalLocationBtn;
  private JRadioButton onlineLocationBtn;
  private JRadioButton publicStatusBtn;
  private JRadioButton privateStatusBtn;

  private final ViewEventBus viewEventBus;
  private final ControllerEventBus controllerEventBus;

  /**
   * Initializes the component with the required fields.
   *
   * @param parent The parent component required for JDialog.
   * @param event The event desired to be edited.
   * @param viewEventBus The event bus to receive messages from the view.
   * @param controllerEventBus The event bus to push messages to the view.
   */
  public EditEventDialog(Window parent, Event event, ViewEventBus viewEventBus,
                         ControllerEventBus controllerEventBus) {
    super(parent, "Edit Event", ModalityType.APPLICATION_MODAL);
    this.originalEvent = event;
    this.viewEventBus = viewEventBus;
    this.controllerEventBus = controllerEventBus;

    setLayout(new BorderLayout(10, 10));
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);

    add(buildContentPanel(), BorderLayout.CENTER);
    add(buildButtonPanel(), BorderLayout.SOUTH);

    pack();

    setSize(maxDialogWidth, maxDialogHeight);
    setMinimumSize(new Dimension(maxDialogWidth, maxDialogHeight));
    setMaximumSize(new Dimension(maxDialogWidth, maxDialogHeight));

    setLocationRelativeTo(parent);

    registerControllerEventHandlers();
  }

  public boolean isConfirmed() {
    return confirmed;
  }

  private void registerControllerEventHandlers() {
    controllerEventBus.subscribe(EditEventSuccessful.class, this::handleSuccess);
    controllerEventBus.subscribe(EditEventFailed.class, this::handleFailure);
  }

  private JPanel buildContentPanel() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setAlignmentX(Component.LEFT_ALIGNMENT);
    panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

    subjectField = new JTextField(originalEvent.subject());
    descriptionArea = buildDescriptionArea(originalEvent.description());
    startSpinner = buildDateTimeSpinner(originalEvent.startsAt());
    endSpinner = buildDateTimeSpinner(originalEvent.endsAt());

    panel.add(labeledField("Subject", subjectField));
    panel.add(Box.createVerticalStrut(10));

    panel.add(labeledField("Description", buildDescriptionScroll(descriptionArea)));
    panel.add(Box.createVerticalStrut(10));

    panel.add(labeledField("Starts At", startSpinner));
    panel.add(Box.createVerticalStrut(10));

    panel.add(labeledField("Ends At", endSpinner));
    panel.add(Box.createVerticalStrut(10));

    panel.add(buildScopeSelectionPanel());
    panel.add(Box.createVerticalStrut(10));

    panel.add(buildLocationSelectionPanel());
    panel.add(Box.createVerticalStrut(10));

    panel.add(buildStatusSelectionPanel());
    panel.add(Box.createVerticalStrut(10));

    return panel;
  }

  private JComponent labeledField(String label, JComponent component) {
    JPanel wrapper = new JPanel();
    wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
    wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel l = new JLabel(label);
    l.setAlignmentX(Component.CENTER_ALIGNMENT);
    l.setFont(l.getFont().deriveFont(Font.BOLD));

    wrapper.add(l);
    wrapper.add(Box.createVerticalStrut(4));
    wrapper.add(component);
    return wrapper;
  }

  private JSpinner buildDateTimeSpinner(ZonedDateTime time) {
    Date initial = Date.from(time.toInstant());

    SpinnerDateModel model = new SpinnerDateModel(initial, null, null, Calendar.MINUTE);
    JSpinner spinner = new JSpinner(model);

    JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "yyyy-MM-dd HH:mm");
    spinner.setEditor(editor);

    return spinner;
  }

  private JTextArea buildDescriptionArea(String text) {
    JTextArea area = new JTextArea(text);
    area.setLineWrap(true);
    area.setWrapStyleWord(true);
    area.setFont(area.getFont().deriveFont(13f));
    return area;
  }

  private JScrollPane buildDescriptionScroll(JTextArea area) {
    JScrollPane scroll = new JScrollPane(area);
    scroll.setPreferredSize(new Dimension(350, 120));
    scroll.setBorder(BorderFactory.createLineBorder(new Color(210, 210, 210)));
    return scroll;
  }

  private JPanel buildScopeSelectionPanel() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel label = new JLabel("Apply changes to:");
    label.setFont(label.getFont().deriveFont(Font.BOLD));

    thisEventBtn = new JRadioButton("This event");
    thisAndFutureBtn = new JRadioButton("This and future events");
    wholeSeriesBtn = new JRadioButton("Whole series");

    // Default selection (adjust if needed)
    thisEventBtn.setSelected(true);

    ButtonGroup group = new ButtonGroup();
    group.add(thisEventBtn);
    group.add(thisAndFutureBtn);
    group.add(wholeSeriesBtn);

    panel.add(label);
    panel.add(Box.createVerticalStrut(4));
    panel.add(thisEventBtn);
    panel.add(thisAndFutureBtn);
    panel.add(wholeSeriesBtn);

    return panel;
  }

  private JPanel buildLocationSelectionPanel() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel label = new JLabel("Location:");
    label.setFont(label.getFont().deriveFont(Font.BOLD));

    physicalLocationBtn = new JRadioButton("Physical");
    onlineLocationBtn = new JRadioButton("Online");

    if (originalEvent.location() != null) {
      if (originalEvent.location() == Location.PHYSICAL) {
        physicalLocationBtn.setSelected(true);
      } else {
        onlineLocationBtn.setSelected(true);
      }
    }

    ButtonGroup group = new ButtonGroup();
    group.add(physicalLocationBtn);
    group.add(onlineLocationBtn);

    panel.add(label);
    panel.add(Box.createVerticalStrut(4));
    panel.add(physicalLocationBtn);
    panel.add(onlineLocationBtn);

    return panel;
  }

  private JPanel buildStatusSelectionPanel() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel label = new JLabel("Status:");
    label.setFont(label.getFont().deriveFont(Font.BOLD));

    privateStatusBtn = new JRadioButton("Private");
    publicStatusBtn = new JRadioButton("Public");

    if (originalEvent.status() != null) {
      if (originalEvent.status() == Status.PRIVATE) {
        privateStatusBtn.setSelected(true);
      } else {
        publicStatusBtn.setSelected(true);
      }
    }

    ButtonGroup group = new ButtonGroup();
    group.add(privateStatusBtn);
    group.add(publicStatusBtn);

    panel.add(label);
    panel.add(Box.createVerticalStrut(4));
    panel.add(privateStatusBtn);
    panel.add(publicStatusBtn);

    return panel;
  }

  private JPanel buildButtonPanel() {
    JButton save = new JButton("Save");
    JButton cancel = new JButton("Cancel");

    save.addActionListener(this::handleSave);
    cancel.addActionListener(e -> {
      confirmed = false;
      dispose();
    });

    JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    panel.add(cancel);
    panel.add(save);

    return panel;
  }

  private ZonedDateTime getUpdatedStart() {
    Date date = (Date) startSpinner.getValue();
    return convertDateToZoned(date, originalEvent.startsAt().getZone());
  }

  private ZonedDateTime getUpdatedEnd() {
    Date date = (Date) endSpinner.getValue();
    return convertDateToZoned(date, originalEvent.endsAt().getZone());
  }

  private boolean validateTimes() {
    ZonedDateTime start = getUpdatedStart();
    ZonedDateTime end = getUpdatedEnd();

    if (!end.isAfter(start)) {
      JOptionPane.showMessageDialog(this, "End time must be after start time.",
          "Invalid Time Range", JOptionPane.ERROR_MESSAGE);
      return false;
    }
    return true;
  }

  private void handleSave(ActionEvent e) {
    if (!validateTimes()) {
      return;
    }

    viewEventBus.publish(new EditEventEvent(originalEvent, new EventV1Dto.Builder(originalEvent)
            .subject(subjectField.getText().trim())
            .description(descriptionArea.getText())
            .location(getEditLocation())
            .status(getEditStatus())
            .startsAt(getUpdatedStart())
            .endsAt(getUpdatedEnd())
            .build(),
          getEditScope()
        )
    );

    confirmed = true;
  }

  private void handleSuccess(EditEventSuccessful event) {
    dispose();
  }

  private void handleFailure(EditEventFailed event) {
    FailureDialog.show(this, event.message);
  }

  private EditEventEvent.EditType getEditScope() {
    if (thisEventBtn.isSelected()) {
      return EditEventEvent.EditType.SINGLE;
    } else if (thisAndFutureBtn.isSelected()) {
      return EditEventEvent.EditType.FORWARD;
    } else {
      return EditEventEvent.EditType.SERIES;
    }
  }

  private Location getEditLocation() {
    if (onlineLocationBtn.isSelected()) {
      return Location.ONLINE;
    }

    return Location.PHYSICAL;
  }

  private Status getEditStatus() {
    if (privateStatusBtn.isSelected()) {
      return Status.PRIVATE;
    }

    return Status.PUBLIC;
  }

  private ZonedDateTime convertDateToZoned(Date date, ZoneId zone) {
    return ZonedDateTime.ofInstant(date.toInstant(), zone);
  }
}


