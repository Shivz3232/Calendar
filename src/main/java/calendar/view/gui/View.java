package calendar.view.gui;

import calendar.view.gui.v1.ViewConfiguration;
import java.awt.event.ActionListener;

public interface View  {
  void display();

  void reDraw();

  ViewConfiguration getViewConfiguration();

  void addActionListener(ActionListener listener);
}
