package calendar.controller.commands;

import calendar.controller.Command;
import calendar.model.Model;
import calendar.view.View;
import java.util.Objects;

public class IcalExportCommand implements Command {
  private final String filePath;

  public IcalExportCommand(String filePath) {
    this.filePath = Objects.requireNonNull(filePath);
  }

  @Override
  public void execute(Model model, View view) {
    model.exportToIcal(filePath);
  }
}
