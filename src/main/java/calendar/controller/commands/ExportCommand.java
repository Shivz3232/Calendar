package calendar.controller.commands;

import calendar.controller.ICommand;
import calendar.model.IEvent;
import calendar.model.IModel;
import calendar.view.IView;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;

public class ExportCommand implements ICommand {
  private final String filePath;

  public ExportCommand(String filePath) {
    this.filePath = filePath;
  }

  @Override
  public void execute(IModel model, IView view) {
    try (BufferedWriter writer = Files.newBufferedWriter(getPathObj(filePath))) {
      writer.write("Subject,Description,Start Date,Start Time,End Date,End Time");
      writer.newLine();

      DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
      DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("hh:mm a");

      for (IEvent e : model.allEvents()) {
        writer.write(String.format("%s,%s,%s,%s,%s,%s",
            escape(e.subject()),
            escape(e.description()),
            e.startsAt().format(dateFmt),
            e.startsAt().format(timeFmt),
            e.endsAt().format(dateFmt),
            e.endsAt().format(timeFmt)
        ));
        writer.newLine();
      }
    } catch (IOException e) {
      throw new IllegalStateException(e.getMessage());
    }
  }

  private Path getPathObj(String path) {
    try {
      return Paths.get(path);
    } catch (InvalidPathException e) {
      throw new IllegalArgumentException("Invalid path");
    }
  }

  private String escape(String value) {
    if (value == null) {
      return "";
    }

    if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
      value = value.replace("\"", "\"\"");
      return "\"" + value + "\"";
    }
    return value;
  }
}
