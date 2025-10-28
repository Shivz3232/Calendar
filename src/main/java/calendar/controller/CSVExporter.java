package calendar.controller;

import calendar.model.IEvent;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;

public class CSVExporter implements IExport {
  public CSVExporter() {}

  private Path getPathObj(String path) {
    try {
      return Paths.get(path);
    } catch (InvalidPathException e) {
      return null;
    }
  }

  public void export(Iterable<IEvent> events, String filePath) throws IOException {
    Path path = getPathObj(filePath);
    if (path == null) {
      throw new IllegalArgumentException("Invalid path");
    }

    try (BufferedWriter writer = Files.newBufferedWriter(path)) {
      writer.write("Subject,Description,Start Date,Start Time,End Date,End Time");
      writer.newLine();

      DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
      DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("hh:mm a");

      for (IEvent e : events) {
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
    }

    System.out.println("Wrote to: " + path.toAbsolutePath());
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
