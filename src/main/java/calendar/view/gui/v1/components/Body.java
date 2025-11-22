package calendar.view.gui.v1.components;

import calendar.controller.gui.ControllerEventBus;
import calendar.view.gui.v1.ViewConfiguration;
import calendar.view.gui.v1.ViewEventBus;
import calendar.view.gui.v1.ViewFormat;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

public class Body extends JPanel implements ActionListener {
  private final Map<ViewFormat, JPanel> panels;

  private final ViewEventBus viewEventBus;
  private final ControllerEventBus controllerEventBus;

  public Body(ViewEventBus viewEventBus, ControllerEventBus controllerEventBus) {
    super();
    this.viewEventBus = Objects.requireNonNull(viewEventBus);
    this.controllerEventBus = Objects.requireNonNull(controllerEventBus);

    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

    this.panels = new HashMap<>();
    panels.put(ViewFormat.MONTH, new MonthView(viewEventBus, controllerEventBus));

    add(panels.get(ViewFormat.MONTH));
  }

  @Override
  public void actionPerformed(ActionEvent e) {

  }
}
