package calendar.view.gui;

import javax.swing.JFrame;

public class JFrameView extends JFrame implements View {
  public JFrameView() {
    super("Calendar");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    pack();
  }

  @Override
  public void display() {
    setVisible(true);
  }
}
