package calendar.controller.textual.commands;

import calendar.controller.textual.Command;
import calendar.model.Model;
import calendar.view.textual.View;
import java.util.Objects;

/**
 * This class represents the command to export calendar in ical format.
 */
public class IcalExportCommand implements Command {
  private final String filePath;

  /**
   * Constructor for ical export command.
   *
   * @param filePath the file path to export to
   */
  public IcalExportCommand(String filePath) {
    this.filePath = Objects.requireNonNull(filePath);
  }

  @Override
  public void execute(Model model, View view) {
    model.exportToIcal(filePath);
  }
}
