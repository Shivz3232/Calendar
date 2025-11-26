package calendar.view.gui.v1.components;

import calendar.controller.gui.ControllerEventBus;
import calendar.controller.gui.events.CreateCalendarRequestEventFailed;
import calendar.controller.gui.events.CreateCalendarRequestEventSuccessful;
import calendar.util.EventListener;
import calendar.view.gui.v1.ViewEventBus;
import calendar.view.gui.v1.events.CreateCalendarRequestEvent;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.time.ZoneId;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Modal dialog for creating a new calendar.
 */
public class CreateCalendarDialog extends JDialog {

  private final Window parent;
  private final ViewEventBus viewEventBus;
  private final ControllerEventBus controllerEventBus;
  private final JComboBox<String> calendarDropdown;
  private final EventListener<CreateCalendarRequestEventSuccessful> successListener;
  private final EventListener<CreateCalendarRequestEventFailed> failureListener;
  private JTextField nameField;
  private JComboBox<String> zoneCombo;
  private boolean confirmed = false;

  /**
   * Constructor for CreateCalendarDialog.
   *
   * @param parent             parent
   * @param controllerEventBus controllerEventBus
   * @param viewEventBus       viewEventBus
   * @param calendarDropdown   calendarDropdown
   */
  public CreateCalendarDialog(Window parent,
                              ControllerEventBus controllerEventBus,
                              ViewEventBus viewEventBus,
                              JComboBox<String> calendarDropdown) {
    super(parent, "Create calendar", ModalityType.APPLICATION_MODAL);
    this.parent = parent;
    this.viewEventBus = viewEventBus;
    this.controllerEventBus = controllerEventBus;
    this.calendarDropdown = calendarDropdown;

    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    setResizable(false);

    this.successListener = this::handleSuccess;
    this.failureListener = this::handleFailure;

    controllerEventBus.subscribe(CreateCalendarRequestEventSuccessful.class, successListener);
    controllerEventBus.subscribe(CreateCalendarRequestEventFailed.class, failureListener);

    buildUi();

    pack();
    setLocationRelativeTo(parent);
  }

  public boolean isConfirmed() {
    return confirmed;
  }

  @Override
  public void dispose() {
    controllerEventBus.unsubscribe(CreateCalendarRequestEventSuccessful.class, successListener);
    controllerEventBus.unsubscribe(CreateCalendarRequestEventFailed.class, failureListener);
    super.dispose();
  }

  private void handleSuccess(CreateCalendarRequestEventSuccessful event) {
    String name = nameField.getText().trim();
    String zoneStr = (String) zoneCombo.getSelectedItem();
    String label = name + " (" + zoneStr + ")";
    calendarDropdown.addItem(label);
    calendarDropdown.setSelectedItem(label);
    confirmed = true;
    dispose();
  }

  private void handleFailure(CreateCalendarRequestEventFailed event) {
    FailureDialog.show(this, event.message);
  }

  private void buildUi() {
    nameField = new JTextField(15);
    nameField.setMaximumSize(new Dimension(250, nameField.getPreferredSize().height));

    zoneCombo = new JComboBox<>(
        ZoneId.getAvailableZoneIds().stream().sorted().toArray(String[]::new));
    zoneCombo.setSelectedItem(ZoneId.systemDefault().toString());

    Dimension zonePref = zoneCombo.getPreferredSize();
    zoneCombo.setMaximumSize(
        new Dimension(250,
            zonePref.getHeight() < 0 ? zonePref.height : zonePref.height));

    JPanel main = new JPanel();
    main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
    main.setPreferredSize(new Dimension(420, 160));

    addField(main, "Calendar name:", nameField);
    addField(main, "Timezone:", zoneCombo);

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    JButton cancel = new JButton("Cancel");
    JButton create = new JButton("Create");
    cancel.addActionListener(e -> dispose());
    create.addActionListener(e -> submit());

    buttons.add(cancel);
    buttons.add(create);

    JPanel padded = new JPanel(new BorderLayout());
    padded.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    padded.add(main, BorderLayout.CENTER);
    padded.add(buttons, BorderLayout.SOUTH);

    getContentPane().setLayout(new BorderLayout());
    getContentPane().add(padded, BorderLayout.CENTER);
  }

  private void submit() {
    String name = nameField.getText().trim();
    if (name.isEmpty()) {
      FailureDialog.show(this, "Calendar name cannot be empty.");
      return;
    }

    String zoneStr = (String) zoneCombo.getSelectedItem();
    ZoneId zoneId = ZoneId.of(zoneStr);

    viewEventBus.publish(new CreateCalendarRequestEvent(name, zoneId));
  }

  private void addField(JPanel panel, String label, Component c) {
    JLabel l = new JLabel(label);
    ((JComponent) l).setAlignmentX(Component.LEFT_ALIGNMENT);
    if (c instanceof JComponent) {
      ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
    }
    panel.add(l);
    panel.add(c);
    panel.add(Box.createVerticalStrut(6));
  }
}
