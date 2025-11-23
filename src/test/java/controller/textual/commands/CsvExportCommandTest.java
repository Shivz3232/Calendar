package controller.textual.commands;

import static org.junit.Assert.assertEquals;

import calendar.controller.textual.Command;
import calendar.controller.textual.commands.CsvExportCommand;
import calendar.model.ModelV1;
import calendar.view.textual.AppendableView;
import calendar.view.textual.View;
import java.time.LocalDateTime;
import java.util.TimeZone;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class to test ExportCommand.
 */
public class CsvExportCommandTest {
  private MockModel model;
  private View view;

  /**
   * Initializes these fields before every test.
   */
  @Before
  public void setUp() {
    model = new MockModel();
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
      String content = model.content;
      assertEquals("Subject,Description,Start Date,Start Time,End Date,End Time"
          + System.lineSeparator()
          + "\"\"\"\",,01/01/2018,12:00 AM,01/02/2018,12:00 AM"
          + System.lineSeparator()
          + "\",\",,01/01/2018,12:00 AM,01/02/2018,12:00 AM"
          + System.lineSeparator()
          + "\"\n\",,01/01/2018,12:00 AM,01/02/2018,12:00 AM"
          + System.lineSeparator(), content);
    } catch (Exception e) {
      assert false;
    }
  }

  private static class MockModel extends ModelV1 {
    public String content;

    @Override
    protected void writeToFile(String filePath, String content) {
      this.content = content;
    }
  }
}
