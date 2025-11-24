package calendar.view.gui.v1.components;

import java.awt.Dimension;
import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JButton;

/**
 * This class wraps the JButton class by allowing for the usage of an image as an icon for the
 * button.
 */
public class IconButton extends JButton {
  /**
   * Initializes the button with the required parameters.
   *
   * @param iconPath Filepath to the icon image.
   * @param size Size of the button.
   * @param actionCommand The command fired when the button is clicked.
   */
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
