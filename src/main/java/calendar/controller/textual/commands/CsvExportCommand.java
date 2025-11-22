package calendar.controller.textual.commands;

import calendar.controller.textual.Command;
import calendar.model.Model;
import calendar.view.textual.View;
import java.util.Objects;

/**
 * This class represents the command used to export all events to csv file.
 */
public class CsvExportCommand implements Command {
  private final String filePath;

  /**
   * This constructor initializes the command with the target file location.
   *
   * @param filePath The path to a file that should contain the exported events in String format.
   */
  public CsvExportCommand(String filePath) {
    this.filePath = Objects.requireNonNull(filePath);
  }

  @Override
  public void execute(Model model, View view) {
    model.exportToCsv(filePath);
  }
}
