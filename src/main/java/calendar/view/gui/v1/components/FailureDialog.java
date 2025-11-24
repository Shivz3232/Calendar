package calendar.view.gui.v1.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * A simple component that can be used to notify user of the reason for failure for any action.
 */
public class FailureDialog extends JDialog {
  /**
   * Initializes the component with the required fields.
   *
   * @param parent  The parent component required for JDialog.
   * @param message The message that will be displayed.
   */
  public FailureDialog(Window parent, String message) {
    super(parent, "Error", ModalityType.APPLICATION_MODAL);

    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    setResizable(false);

    add(buildContent(message), BorderLayout.CENTER);
    pack();
    setLocationRelativeTo(parent);
  }

  /**
   * This method can be used to quickly display an error message without having to initialize
   * the class.
   *
   * @param parent  The parent component required for JDialog.
   * @param message The message that will be displayed by the dialog.
   */
  public static void show(Window parent, String message) {
    FailureDialog dialog = new FailureDialog(parent, message);
    dialog.setVisible(true);
  }

  private JPanel buildContent(String message) {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
    panel.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel msgLabel = new JLabel("<html>" + message + "</html>");
    msgLabel.setForeground(new Color(180, 0, 0)); // subtle red
    msgLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    JButton okButton = new JButton("OK");
    okButton.setAlignmentX(Component.CENTER_ALIGNMENT);
    okButton.addActionListener(e -> dispose());

    panel.add(msgLabel);
    panel.add(Box.createVerticalStrut(16));
    panel.add(okButton);

    return panel;
  }
}

