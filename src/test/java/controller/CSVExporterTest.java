package controller;

import static org.junit.Assert.assertEquals;

import calendar.controller.CSVExporter;
import calendar.controller.IExport;
import calendar.model.Event;
import calendar.model.IEvent;
import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.testng.reporters.Files;

public class CSVExporterTest {
  private IExport csvExporter;

  @Before
  public void setUp() {
    csvExporter = new CSVExporter();
  }

  @Test
  public void testInvalidPath() {
    try {
      csvExporter.export(new ArrayList<>(), "invalid/path\0name.csv");
    } catch (IllegalArgumentException e) {
      assert true;
    } catch (Exception e) {
      assert false;
    }
  }

  @Test
  public void testEscapeCharacters() {
    List<IEvent> events = new ArrayList<>();
    events.add(
        new Event.Builder()
          .subject("\",\n")
          .startsAt(LocalDateTime.parse("2018-01-01T00:00:00"))
          .endsAt(LocalDateTime.parse("2018-02-01T00:00:00"))
          .build()
    );

    try {
      csvExporter.export(events, "tmp/escapeChars.csv");
    } catch (Exception e) {
      assert false;
    }

    try {
      String content = Files.readFile(new File("tmp/escapeChars.csv"));
      assertEquals(
          "Subject,Description,Start Date,Start Time,End Date,End Time\n" +
              "\"\"\",\n\",,01/01/2018,12:00 AM,01/02/2018,12:00 AM\n",
          content
      );
    } catch (Exception e) {
      assert false;
    }
  }
}
