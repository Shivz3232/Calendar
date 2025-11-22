package calendar.view.gui.v1.components;

import calendar.controller.gui.Action;
import java.awt.Dimension;
import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JButton;

public class IconButton extends JButton {
  public IconButton(String iconPath, int size, String actionCommand) {
    super();

    Image raw = new ImageIcon(iconPath).getImage();
    Image scaled = raw.getScaledInstance(size, size, Image.SCALE_SMOOTH);
    setIcon(new ImageIcon(scaled));

    setPreferredSize(new Dimension(size, size));
    setMinimumSize(new Dimension(size, size));
    setMaximumSize(new Dimension(size, size));

    setFocusPainted(false);
    setBorderPainted(false);
    setContentAreaFilled(false);

    setActionCommand(actionCommand);
  }
}
