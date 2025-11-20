package calendar.view.gui.v1;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JFrame;

public class View extends JFrame implements calendar.view.gui.View {
  private ViewConfiguration configuration;

  public View() {
    super("Calendar");
    configuration = new ViewConfiguration(ViewFormat.MONTH);

    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());
    setMinimumSize(new Dimension(650, 500));

    add(new Header(configuration), BorderLayout.NORTH);
    add(new Body(configuration), BorderLayout.CENTER);
  }

  @Override
  public void display() {
    setVisible(true);
  }
}
