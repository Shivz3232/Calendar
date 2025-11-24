package calendar.view.gui.v1.components;

import calendar.controller.gui.ControllerEventBus;
import calendar.model.Event;
import calendar.view.gui.v1.ViewEventBus;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.time.DayOfWeek;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextArea;

/**
 * This class represents the component responsible for displaying all the details of a
 * calendar event.
 *
 * <p>It uses the event buses for communicating to and from the controller.
 */
public class EventDetailsDialog extends JDialog {
  private final int maxDialogWidth = 350;
  private final int maxDialogHeight = 400;
  private final int maxTitleChars = 50;

  private final Event event;
  private final ViewEventBus viewEventBus;
  private final ControllerEventBus controllerEventBus;

  /**
   * Initializes the component with the required fields.
   *
   * @param parent The parent component required for JDialog.
   * @param event The event whose details need to displayed.
   * @param viewEventBus The event bus to receive messages from the view.
   * @param controllerEventBus The event bus to push messages to the view.
   */
  public EventDetailsDialog(Window parent, Event event, ViewEventBus viewEventBus,
                            ControllerEventBus controllerEventBus) {
    super(parent, "Event Details", ModalityType.APPLICATION_MODAL);
    this.event = event;
    this.viewEventBus = viewEventBus;
    this.controllerEventBus = controllerEventBus;

    setLayout(new BorderLayout(10, 10));
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);

    add(buildContentPanel(), BorderLayout.CENTER);
    add(buildButtonPanel(), BorderLayout.SOUTH);

    pack();
    setSize(maxDialogWidth, maxDialogHeight);
    setMinimumSize(new Dimension(maxDialogWidth, maxDialogHeight));
    setMaximumSize(new Dimension(maxDialogWidth, maxDialogHeight));
    setLocationRelativeTo(parent);
  }

  private JPanel buildContentPanel() {
    JPanel content = new JPanel();
    content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
    content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

    content.add(buildTitleLabel());
    content.add(Box.createVerticalStrut(12));

    addDetailRows(content);
    content.add(Box.createVerticalStrut(12));
    content.add(sectionSeparator());
    content.add(Box.createVerticalStrut(12));

    addDescriptionArea(content);

    return content;
  }

  private JPanel buildButtonPanel() {
    JButton editButton = new JButton("Edit");
    JButton closeButton = new JButton("Close");

    editButton.addActionListener(e -> openEditDialog());

    closeButton.addActionListener(e -> dispose());

    JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    panel.add(editButton);
    panel.add(closeButton);
    return panel;
  }

  private void openEditDialog() {
    EditEventDialog editDialog = new EditEventDialog(this, event, viewEventBus, controllerEventBus);
    editDialog.setVisible(true);

    if (!editDialog.isConfirmed()) {
      return;
    }

    dispose();
  }


  private JComponent buildTitleLabel() {
    String title = event.subject();
    String displayed = truncateWithEllipsis(title, maxTitleChars);

    JTextArea titleArea = new JTextArea(displayed);
    titleArea.setFont(titleArea.getFont().deriveFont(Font.BOLD, 18f));
    titleArea.setEditable(false);
    titleArea.setFocusable(false);
    titleArea.setOpaque(false);
    titleArea.setWrapStyleWord(true);
    titleArea.setLineWrap(true);
    titleArea.setAlignmentX(Component.LEFT_ALIGNMENT);

    // Limit visual height so only ~2 lines show
    titleArea.setMaximumSize(new Dimension(maxDialogWidth,
        titleArea.getFontMetrics(titleArea.getFont()).getHeight() * 2 + 10));

    return titleArea;
  }

  private void addDetailRows(JPanel content) {
    content.add(detailRow("From: ", formatDateTime(event.startsAt())));
    content.add(detailRow("To: ", formatDateTime(event.endsAt())));

    if (event.location() != null && event.location().name() != null) {
      content.add(detailRow("Location: ", event.location().name()));
    }

    if (event.weekdays() != null && !event.weekdays().isEmpty()) {
      content.add(detailRow("Repeats: ", formatWeekdays(event.weekdays())));
    }
  }

  private JPanel detailRow(String label, String value) {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setAlignmentX(Component.LEFT_ALIGNMENT);
    panel.setOpaque(false);
    panel.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));

    JLabel l = new JLabel(label);
    l.setFont(l.getFont().deriveFont(Font.BOLD, 13f));

    JLabel v = new JLabel(value);
    v.setFont(v.getFont().deriveFont(13f));

    panel.add(l, BorderLayout.WEST);
    panel.add(v, BorderLayout.CENTER);
    return panel;
  }

  private void addDescriptionArea(JPanel content) {
    JLabel descLabel = new JLabel("Description");
    descLabel.setFont(descLabel.getFont().deriveFont(Font.BOLD, 14f));
    descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    content.add(descLabel);
    content.add(Box.createVerticalStrut(6));

    JTextArea descArea = new JTextArea(event.description());
    descArea.setLineWrap(true);
    descArea.setWrapStyleWord(true);
    descArea.setEditable(false);
    descArea.setFont(descArea.getFont().deriveFont(13f));

    JScrollPane scroll = new JScrollPane(descArea);
    scroll.setPreferredSize(new Dimension(350, 150));
    scroll.setBorder(BorderFactory.createLineBorder(new Color(210, 210, 210)));
    scroll.setAlignmentX(Component.LEFT_ALIGNMENT);

    content.add(scroll);
  }

  private JComponent sectionSeparator() {
    JSeparator sep = new JSeparator();
    sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
    return sep;
  }

  private String formatDateTime(ZonedDateTime zdt) {
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE, MMM d yyyy  h:mm a");
    return zdt.format(fmt);
  }

  private String formatWeekdays(Set<DayOfWeek> days) {
    return days.stream().sorted().map(d -> d.getDisplayName(TextStyle.SHORT, Locale.getDefault()))
        .collect(Collectors.joining(", "));
  }

  private String truncateWithEllipsis(String text, int maxChars) {
    if (text.length() <= maxChars) {
      return text;
    }
    return text.substring(0, maxChars - 1).trim() + "…";
  }
}


