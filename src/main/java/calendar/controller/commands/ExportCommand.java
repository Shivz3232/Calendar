package calendar.controller.commands;

import calendar.controller.CSVExporter;
import calendar.controller.ICommand;
import calendar.model.IModel;
import calendar.view.IView;
import java.io.IOException;

public class ExportCommand implements ICommand {
  private final String filepath;

  public ExportCommand(String filepath) {
    this.filepath = filepath;
  }

  @Override
  public void execute(IModel model, IView view) {
    try {
      new CSVExporter().export(model.allEvents(), filepath);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
