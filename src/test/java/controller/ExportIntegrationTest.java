package controller;

import static org.junit.Assert.assertEquals;

import calendar.controller.ControllerV1;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.view.AppendableView;
import calendar.view.View;
import java.io.File;
import java.io.StringReader;
import java.util.TimeZone;
import org.junit.Before;
import org.junit.Test;
import org.testng.reporters.Files;

/**
 * A Junit test class to test if the exported file contains the right content.
 */
public class ExportIntegrationTest {
  //  private Model model;
  //  private View view;
  //  private Appendable output;
  //
  //  /**
  //   * Setus up the model and an appendable view.
  //   */
  //  @Before
  //  public void setUp() {
  //    model = new ModelV1();
  //    model.createCalendar("test", TimeZone.getTimeZone("UTC"));
  //    model.useCalendar("test");
  //    output = new StringBuilder();
  //    view = new AppendableView(output);
  //  }
  //
  //  @Test
  //  public void testCsvExportCommand() {
  //    run("create event A on 2025-10-01" + System.lineSeparator()
  //        + "export cal tmp/test.csv" + System.lineSeparator());
  //
  //    System.out.println(output.toString());
  //
  //    try {
  //      String content = Files.readFile(new File("tmp/test.csv"));
  //      assertEquals(
  //          "Subject,Description,Start Date,Start Time,End Date,End Time\n"
  //              + "A,,01/10/2025,08:00 AM,01/10/2025,05:00 PM\n",
  //          content
  //      );
  //    } catch (Exception e) {
  //      System.out.println(e.getMessage());
  //      assert false;
  //    }
  //  }
  //
  //  @Test
  //  public void testIcalExportCommand() {
  //    run("create calendar --name test --timezone America/New_York" + System.lineSeparator()
  //        + "use calendar --name test" + System.lineSeparator()
  //        + "create event A from 2025-10-01T08:00 to 2025-10-01T17:00" + System.lineSeparator()
  //        + "export cal tmp/test.ics" + System.lineSeparator());
  //
  //    try {
  //      String content = Files.readFile(new File("tmp/test.ics"));
  //
  //      String expected =
  //          "BEGIN:VCALENDAR" + System.lineSeparator()
  //              + "VERSION:2.0" + System.lineSeparator()
  //              + "PRODID: Test" + System.lineSeparator()
  //              + "BEGIN:VEVENT" + System.lineSeparator()
  //              + "SUMMARY:A" + System.lineSeparator()
  //              + "DTSTAMP:20251001T080000" + System.lineSeparator()
  //              + "DTSTART:20251001T080000" + System.lineSeparator()
  //              + "DTEND:20251001T170000" + System.lineSeparator()
  //              + "END:VEVENT" + System.lineSeparator()
  //              + "END:VCALENDAR" + System.lineSeparator();
  //
  //      assertEquals(expected, content);
  //    } catch (Exception e) {
  //      System.out.println(e.getMessage());
  //      assert false;
  //    }
  //  }
  //
  //  private void run(String commands) {
  //    Readable input = new StringReader(
  //        commands
  //            + "exit" + System.lineSeparator()
  //    );
  //
  //    new ControllerV1(input).go(model, view);
  //  }
}
