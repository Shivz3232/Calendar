package calendar.view.gui.v1;

import calendar.controller.gui.ControllerEventBus;
import calendar.view.gui.v1.components.Body;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * This class represents the GUI view.
 */
public class View extends JFrame implements calendar.view.gui.View {
  private final JPanel body;

  private final ViewEventBus viewEventBus;
  private final ControllerEventBus controllerEventBus;

  /**
   * Initializes the View with the required parameters.
   *
   * @param viewEventBus The event bus to receive messages from the view.
   * @param controllerEventBus The event bus to push messages to the view.
   */
  public View(ViewEventBus viewEventBus, ControllerEventBus controllerEventBus) {
    super("Calendar");
    this.viewEventBus = viewEventBus;
    this.controllerEventBus = controllerEventBus;

    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());
    setMinimumSize(new Dimension(650, 500));

    this.body = new Body(viewEventBus, controllerEventBus);
    add(this.body, BorderLayout.CENTER);
  }

  @Override
  public void display() {
    setVisible(true);
  }
}
