package calendar.view.gui.v1.components;

import calendar.controller.gui.ControllerEventBus;
import calendar.view.gui.v1.ViewEventBus;
import calendar.view.gui.v1.ViewFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

/**
 * This class represents the body panel of the calendar view.
 *
 * <p>It hosts the panels for different view formats like day, week and month.
 *
 * <p>It currently only supports month view.
 */
public class Body extends JPanel {
  private final Map<ViewFormat, JPanel> panels;

  private final ViewEventBus viewEventBus;
  private final ControllerEventBus controllerEventBus;

  /**
   * Initializes the component with a view and controller event bus.
   *
   * @param viewEventBus The event bus to receive messages from the view.
   * @param controllerEventBus The event bus to push messages to the view.
   */
  public Body(ViewEventBus viewEventBus, ControllerEventBus controllerEventBus) {
    super();
    this.viewEventBus = Objects.requireNonNull(viewEventBus);
    this.controllerEventBus = Objects.requireNonNull(controllerEventBus);

    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

    this.panels = new HashMap<>();
    panels.put(ViewFormat.MONTH, new MonthView(viewEventBus, controllerEventBus));

    add(panels.get(ViewFormat.MONTH));
  }
}
