package calendar.view.gui.v1.components;

import calendar.view.gui.v1.ViewEventBus;
import calendar.view.gui.v1.events.ActiveCalendarChangedEvent;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JComboBox;

/**
 * Class for CalendarSelectionHandler.
 */
public class CalendarSelectionHandler implements ActionListener {

  private final ViewEventBus viewEventBus;
  private final JComboBox<String> calendarDropdown;

  /**
   * Constructor for CalendarSelectionHandler.
   *
   * @param viewEventBus viewEventBus
   * @param calendarDropdown calendarDropdown
   */
  public CalendarSelectionHandler(ViewEventBus viewEventBus, JComboBox<String> calendarDropdown) {
    this.viewEventBus = viewEventBus;
    this.calendarDropdown = calendarDropdown;
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    Object sel = calendarDropdown.getSelectedItem();
    if (sel == null) {
      return;
    }

    String label = sel.toString();
    int idx = label.lastIndexOf(" (");
    String name = (idx > 0) ? label.substring(0, idx) : label;

    viewEventBus.publish(new ActiveCalendarChangedEvent(name));
  }
}
