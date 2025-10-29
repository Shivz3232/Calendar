package calendar.controller.commands;

import calendar.controller.Command;
import calendar.model.Event;
import calendar.model.Model;
import calendar.util.PathObj;
import calendar.view.View;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.time.format.DateTimeFormatter;

public class ExportCommand implements Command {
  private final String filePath;

  public ExportCommand(String filePath) {
    this.filePath = filePath;
  }

  @Override
  public void execute(Model model, View view) {
    try (BufferedWriter writer = newWriter(filePath)) {
      writer.write("Subject,Description,Start Date,Start Time,End Date,End Time");
      writer.newLine();

      DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
      DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("hh:mm a");

      for (Event e : model.allEvents()) {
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

  protected BufferedWriter newWriter(String filePath) throws IOException {
    return Files.newBufferedWriter(PathObj.getPathObj(filePath));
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
