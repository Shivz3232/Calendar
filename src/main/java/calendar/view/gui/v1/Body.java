package calendar.view.gui.v1;

import java.util.HashMap;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

public class Body extends JPanel {
  private final ViewConfiguration configuration;
  private final HashMap<ViewFormat, JPanel> panels = new HashMap<>();

  public Body(ViewConfiguration configuration) {
    super();
    this.configuration = configuration;

    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

    panels.put(ViewFormat.MONTH, new MonthView(configuration));

    add(panels.get(ViewFormat.MONTH));
  }
}
