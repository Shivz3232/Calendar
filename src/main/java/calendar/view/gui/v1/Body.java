package calendar.view.gui.v1;

import calendar.view.gui.v1.components.MonthView;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Objects;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

public class Body extends JPanel {
  private final ViewConfiguration configuration;
  private final ActionListener actionListener;
  private final HashMap<ViewFormat, JPanel> panels = new HashMap<>();

  public Body(ViewConfiguration configuration, ActionListener actionListener) {
    super();
    this.configuration = Objects.requireNonNull(configuration);
    this.actionListener = Objects.requireNonNull(actionListener);

    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

    panels.put(ViewFormat.MONTH, new MonthView(this.configuration, actionListener));

    add(panels.get(ViewFormat.MONTH));
  }
}
