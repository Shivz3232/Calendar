package controller.commands;

import static org.junit.Assert.assertEquals;

import calendar.controller.Command;
import calendar.controller.commands.CsvExportCommand;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.view.AppendableView;
import calendar.view.View;
import java.io.File;
import java.time.LocalDateTime;
import java.util.TimeZone;
import org.junit.Before;
import org.junit.Test;
import org.testng.reporters.Files;

/**
 * Test class to test ExportCommand.
 */
public class CsvExportCommandTest {
  private Model model;
  private View view;

  /**
   * Initializes these fields before every test.
   */
  @Before
  public void setUp() {
    model = new ModelV1();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");
    model.createEvent(builder -> {
      builder.subject("\"").startsAt(
              LocalDateTime.parse("2018-01-01T00:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2018-02-01T00:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(builder -> {
      builder.subject(",").startsAt(
              LocalDateTime.parse("2018-01-01T00:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2018-02-01T00:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(builder -> {
      builder.subject("\n").startsAt(
              LocalDateTime.parse("2018-01-01T00:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2018-02-01T00:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    view = new AppendableView(new StringBuilder());
  }

  @Test
  public void testInvalidPath() {
    Command command = new CsvExportCommand("invalid/path\0name.csv");

    try {
      command.execute(model, view);
    } catch (IllegalArgumentException e) {
      assert true;
    } catch (Exception e) {
      assert false;
    }
  }

  @Test
  public void testEscapeCharacters() {
    Command command = new CsvExportCommand("tmp/escapeChars.csv");

    try {
      command.execute(model, view);
    } catch (IllegalStateException e) {
      System.out.println(e.getMessage());
      assert false;
    }

    try {
      String content = Files.readFile(new File("tmp/escapeChars.csv"));
      assertEquals("Subject,Description,Start Date,Start Time,End Date,End Time\n"
          + "\"\"\"\",,01/01/2018,12:00 AM,01/02/2018,12:00 AM\n"
          + "\",\",,01/01/2018,12:00 AM,01/02/2018,12:00 AM\n"
          + "\"\n\",,01/01/2018,12:00 AM,01/02/2018,12:00 AM\n", content);
    } catch (Exception e) {
      assert false;
    }
  }

  @Test
  public void testIoException() {
    class TestExportCommand extends CsvExportCommand {
      public TestExportCommand(String filePath) {
        super(filePath);
      }
    }

    Command command = new TestExportCommand("temp/escapeChars.csv");

    try {
      command.execute(model, view);
      assert false;
    } catch (IllegalStateException e) {
      assert true;
    } catch (Exception e) {
      assert false;
    }
  }
}
