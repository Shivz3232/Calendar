package calendar.view.gui.v1.components;

import calendar.view.gui.v1.ViewEventBus;
import calendar.view.gui.v1.events.CreateCalendarRequestEvent;

import java.awt.Component;
import java.awt.GridLayout;
import java.time.ZoneId;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class CreateCalendarDialog {

  private CreateCalendarDialog() {
    // utility class
  }

  public static void showCreateCalendarDialog(
      Component parent,
      ViewEventBus viewEventBus,
      JComboBox<String> calendarDropdown) {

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
        parent,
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
          parent,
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

    // Publish request for controller to create & switch calendar
    viewEventBus.publish(new CreateCalendarRequestEvent(name, zoneId));

    // Update dropdown on view side: "name (ZoneId)"
    String label = name + " (" + zoneId + ")";
    calendarDropdown.addItem(label);
    calendarDropdown.setSelectedItem(label);
  }
}
