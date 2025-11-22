package calendar.view.gui.v1;

import calendar.controller.gui.Action;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;

public class View extends JFrame implements calendar.view.gui.View, ActionListener {
  private final ViewConfiguration configuration;
  private final List<ActionListener> actionListeners;

  public View() {
    super("Calendar");

    this.configuration = new ViewConfiguration();
    this.actionListeners = new ArrayList<>();

    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());
    setMinimumSize(new Dimension(650, 500));
  }

  @Override
  public void display() {
    reDraw();
    setVisible(true);
  }

  @Override
  public void reDraw() {
    getContentPane().removeAll();

    add(new Header(configuration, this), BorderLayout.NORTH);
    add(new Body(configuration, this), BorderLayout.CENTER);

    revalidate();
    repaint();
  }

  @Override
  public ViewConfiguration getViewConfiguration() {
    return this.configuration;
  }

  @Override
  public void addActionListener(ActionListener listener) {
    actionListeners.add(listener);
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    for (ActionListener listener : actionListeners) {
      listener.actionPerformed(e);
    }
  }
}
