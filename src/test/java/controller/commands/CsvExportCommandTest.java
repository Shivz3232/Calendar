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
      assertEquals("Subject,Description,Start Date,Start Time,End Date,End Time\n" +
          "\"\"\"\",,01/01/2018,12:00 AM,01/02/2018,12:00 AM\n" +
          "\",\",,01/01/2018,12:00 AM,01/02/2018,12:00 AM\n" +
          "\"\n\",,01/01/2018,12:00 AM,01/02/2018,12:00 AM\n", content);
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

//  @Test
//  public void testExportedOutput() {
//    class TestExportCommand extends CsvExportCommand {
//      public String content;
//
//      /**
//       * This constructor initializes the command with the target file location.
//       *
//       * @param filePath The path to a file that should contain the exported events in
//       *                 String format.
//       */
//      public TestExportCommand(String filePath) {
//        super(filePath);
//      }
//    }
//
//    model = new ModelV1();
//    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
//    model.useCalendar("test");
//    model.createEvent(builder -> {
//      builder.subject(",").startsAt(
//              LocalDateTime.parse("2025-10-01T08:00").atZone(TimeZone.getDefault().toZoneId()))
//          .endsAt(LocalDateTime.parse("2025-10-01T17:00").atZone(TimeZone.getDefault().toZoneId()));
//    });
//    model.createEvent(builder -> {
//      builder.subject("A").startsAt(
//              LocalDateTime.parse("2025-10-01T08:00").atZone(TimeZone.getDefault().toZoneId()))
//          .endsAt(LocalDateTime.parse("2025-10-01T17:00").atZone(TimeZone.getDefault().toZoneId()));
//    });
//    model.createEvent(builder -> {
//      builder.subject("\"").startsAt(
//              LocalDateTime.parse("2025-10-01T08:00").atZone(TimeZone.getDefault().toZoneId()))
//          .endsAt(LocalDateTime.parse("2025-10-01T17:00").atZone(TimeZone.getDefault().toZoneId()));
//    });
//    model.createEvent(builder -> {
//      builder.subject("\n").startsAt(
//              LocalDateTime.parse("2025-10-01T08:00").atZone(TimeZone.getDefault().toZoneId()))
//          .endsAt(LocalDateTime.parse("2025-10-01T17:00").atZone(TimeZone.getDefault().toZoneId()));
//    });
//
//    TestExportCommand command = new TestExportCommand("tmp/test.csv");
//
//    command.execute(model, view);
//
//    assertEquals(
//        "Subject,Description,Start Date,Start Time,End Date,End Time" + System.lineSeparator() +
//            "\",\",,01/10/2025,08:00 AM,01/10/2025,05:00 PM" + System.lineSeparator() +
//            "A,,01/10/2025,08:00 AM,01/10/2025,05:00 PM" + System.lineSeparator() +
//            "\"\"\"\",,01/10/2025,08:00 AM,01/10/2025,05:00 PM" + System.lineSeparator() +
//            "\"\n\",,01/10/2025,08:00 AM,01/10/2025,05:00 PM" + System.lineSeparator(),
//        command.content);
//  }

//  @Test
//  public void testExportedOutput2() {
//    class TestExportCommand extends CsvExportCommand {
//      public StringBuilder content;
//
//      /**
//       * This constructor initializes the command with the target file location.
//       *
//       * @param filePath The path to a file that should contain the exported events
//       *                 in String format.
//       */
//      public TestExportCommand(String filePath) {
//        super(filePath);
//        content = new StringBuilder();
//      }
//    }
//
//    model = new ModelV1();
//    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
//    model.useCalendar("test");
//    model.createEvent(builder -> {
//      builder.subject("A").startsAt(
//              LocalDateTime.parse("2025-10-01T08:00").atZone(TimeZone.getDefault().toZoneId()))
//          .endsAt(LocalDateTime.parse("2025-10-01T17:00").atZone(TimeZone.getDefault().toZoneId()));
//    });
//
//    TestExportCommand command = new TestExportCommand("tmp/test.csv");
//
//    command.execute(model, view);
//
//    assertEquals(
//        "Subject,Description,Start Date,Start Time,End Date,End Time" + System.lineSeparator() +
//            "A,,01/10/2025,08:00 AM,01/10/2025,05:00 PM" + System.lineSeparator(),
//        command.content.toString());
//  }
}
