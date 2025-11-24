package calendar.view.gui.v1.components;

import calendar.controller.gui.ControllerEventBus;
import calendar.view.gui.v1.ViewEventBus;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;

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

    // Left side: buttons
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

    // We know default calendar exists from controller initialization
    calendarDropdown.addItem("default (" + java.time.ZoneId.systemDefault() + ")");

    // Fix width so long names don't stretch UI
    Dimension pref = new Dimension(220, calendarDropdown.getPreferredSize().height);
    calendarDropdown.setPreferredSize(pref);
    calendarDropdown.setMaximumSize(pref);

    // Renderer truncates only name, keeps timezone visible
    calendarDropdown.setRenderer(createEllipsisRenderer(22));

    rightPanel.add(calendarDropdown);

    add(leftButtonsPanel, BorderLayout.WEST);
    add(rightPanel, BorderLayout.EAST);

    // Wire interactions (delegation to helpers)
    createEventButton.addActionListener(
        e -> CreateEventDialog.showCreateEventDialog(this, viewEventBus));

    createCalendarButton.addActionListener(
        e -> CreateCalendarDialog.showCreateCalendarDialog(this, viewEventBus, calendarDropdown));

    calendarDropdown.addActionListener(
        new CalendarSelectionHandler(viewEventBus, calendarDropdown));
  }

  /**
   * Renderer that truncates only the calendar name part and keeps the timezone visible.
   * Expected format: "name (ZoneId)".
   */
  private static ListCellRenderer<? super String> createEllipsisRenderer(int maxNameChars) {
    return new DefaultListCellRenderer() {
      @Override
      public Component getListCellRendererComponent(
          JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {

        Component c = super.getListCellRendererComponent(
            list, value, index, isSelected, cellHasFocus);

        if (c instanceof JLabel && value != null) {
          JLabel lbl = (JLabel) c;
          String full = value.toString();

          int idx = full.lastIndexOf(" (");
          if (idx == -1) {
            // No timezone part – just truncate whole string if needed
            String s = full;
            if (s.length() > maxNameChars) {
              int limit = Math.max(3, maxNameChars);
              lbl.setText(s.substring(0, limit - 3) + "...");
            } else {
              lbl.setText(s);
            }
          } else {
            String namePart = full.substring(0, idx);  // before " ("
            String tzPart = full.substring(idx);       // " (ZoneId)"

            if (namePart.length() > maxNameChars) {
              int limit = Math.max(3, maxNameChars);
              namePart = namePart.substring(0, limit - 3) + "...";
            }
            lbl.setText(namePart + tzPart);
          }
        }

        return c;
      }
    };
  }
}
