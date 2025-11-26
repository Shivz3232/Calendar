package calendar.view.gui.v1.components;

import calendar.controller.gui.ControllerEventBus;
import calendar.view.gui.v1.ViewEventBus;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Footer bar: create-event, create-calendar buttons and active calendar dropdown.
 */
public class Footer extends JPanel {

  private final ViewEventBus viewEventBus;
  private final ControllerEventBus controllerEventBus;

  private final JButton createEventButton;
  private final JButton createCalendarButton;
  private final JComboBox<String> calendarDropdown;

  /**
   * Constructor for Footer.
   *
   * @param viewEventBus       ViewEventBus
   * @param controllerEventBus ControllerEventBus
   */
  public Footer(ViewEventBus viewEventBus, ControllerEventBus controllerEventBus) {
    super(new BorderLayout());
    this.viewEventBus = viewEventBus;
    this.controllerEventBus = controllerEventBus;

    createEventButton = new JButton("Create Event");
    createCalendarButton = new JButton("Create Calendar");

    JPanel left = new JPanel();
    left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
    left.add(createEventButton);
    left.add(Box.createHorizontalStrut(8));
    left.add(createCalendarButton);

    calendarDropdown = new JComboBox<>();
    calendarDropdown.addItem("default (" + java.time.ZoneId.systemDefault() + ")");

    Dimension pref = new Dimension(230, calendarDropdown.getPreferredSize().height);
    calendarDropdown.setPreferredSize(pref);
    calendarDropdown.setMaximumSize(pref);

    JPanel right = new JPanel();
    right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
    right.add(calendarDropdown);

    add(left, BorderLayout.WEST);
    add(right, BorderLayout.EAST);

    createEventButton.addActionListener(e -> openEventDialog());
    createCalendarButton.addActionListener(e -> openCalendarDialog());
    calendarDropdown.addActionListener(new CalendarSelectionHandler(viewEventBus,
        calendarDropdown));
  }

  private void openEventDialog() {
    Window parent = SwingUtilities.getWindowAncestor(this);
    CreateEventDialog dialog = new CreateEventDialog(parent, controllerEventBus, viewEventBus);
    dialog.setVisible(true);
  }

  private void openCalendarDialog() {
    Window parent = SwingUtilities.getWindowAncestor(this);
    CreateCalendarDialog dialog =
        new CreateCalendarDialog(parent, controllerEventBus, viewEventBus, calendarDropdown);
    dialog.setVisible(true);
  }
}
