package calendar.view.gui.v1.components;

import javax.swing.*;
import java.awt.*;

public class FailureDialog extends JDialog {
  public FailureDialog(Window parent, String message) {
    super(parent, "Error", ModalityType.APPLICATION_MODAL);

    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    setResizable(false);

    add(buildContent(message), BorderLayout.CENTER);
    pack();
    setLocationRelativeTo(parent);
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

  public static void show(Window parent, String message) {
    FailureDialog dialog = new FailureDialog(parent, message);
    dialog.setVisible(true);
  }
}

