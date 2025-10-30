package controller;

import static org.junit.Assert.assertEquals;

import calendar.controller.ControllerV1;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.view.AppendableView;
import calendar.view.View;
import java.io.File;
import java.io.StringReader;
import org.junit.Before;
import org.junit.Test;
import org.testng.reporters.Files;

/**
 * This is a test class to test the Controller.
 */
public class ControllerV1Test {
  private Model model;
  private View view;
  private Appendable output;

  /**
   * Set up these fields before every test.
   */
  @Before
  public void setUp() {
    model = new ModelV1();
    output = new StringBuilder();
    view = new AppendableView(output);
  }

  @Test
  public void testCreateEvent() {
    Readable input = new StringReader(
        "create event A from 2025-10-25T10:00 to 2025-10-25T14:00\n"
            + "print events on 2025-10-25\n"
            + "exit\n"
    );

    run(input);

    assertEquals(
        "A - 2025-10-25T10:00 - 2025-10-25T14:00\n",
        output.toString()
    );
  }

  @Test
  public void testCreateEventWithRepetition() {
    Readable input = new StringReader(
        "create event A from 2025-10-15T10:00 to 2025-10-15T14:00 repeats WS for 3 times\n"
            + "print events from 2025-10-01T00:00 to 2025-11-01T00:00\n"
            + "exit\n"
    );

    run(input);

    assertEquals(
        "A - 2025-10-15T10:00 - 2025-10-15T14:00\n"
            + "A - 2025-10-18T10:00 - 2025-10-18T14:00\n"
            + "A - 2025-10-22T10:00 - 2025-10-22T14:00\n",
        output.toString()
    );
  }

  @Test
  public void testCreateEventWithRepeatUntil() {
    Readable input = new StringReader(
        "create event A from 2025-10-15T10:00 to 2025-10-15T14:00 repeats WS until 2025-10-25\n"
            + "print events from 2025-10-01T00:00 to 2025-11-01T00:00\n"
            + "exit\n"
    );

    run(input);

    assertEquals(
        "A - 2025-10-15T10:00 - 2025-10-15T14:00\n"
            + "A - 2025-10-18T10:00 - 2025-10-18T14:00\n"
            + "A - 2025-10-22T10:00 - 2025-10-22T14:00\n"
            + "A - 2025-10-25T10:00 - 2025-10-25T14:00\n",
        output.toString()
    );
  }

  @Test
  public void testCreateAllDayEvent() {
    Readable input = new StringReader(
        "create event A on 2025-10-25\n"
            + "print events on 2025-10-25\n"
            + "exit\n"
    );

    run(input);

    assertEquals(
        "A - 2025-10-25T08:00 - 2025-10-25T17:00\n",
        output.toString()
    );
  }

  @Test
  public void testCreateAllDayEventWithRepetition() {
    Readable input = new StringReader(
        "create event A on 2025-10-19 repeats UMTWRFS for 7 times\n"
            + "print events from 2025-10-01T00:00 to 2025-11-01T00:00\n"
            + "exit\n"
    );

    run(input);

    assertEquals("A - 2025-10-19T08:00 - 2025-10-19T17:00\n"
        + "A - 2025-10-20T08:00 - 2025-10-20T17:00\n"
        + "A - 2025-10-21T08:00 - 2025-10-21T17:00\n"
        + "A - 2025-10-22T08:00 - 2025-10-22T17:00\n"
        + "A - 2025-10-23T08:00 - 2025-10-23T17:00\n"
        + "A - 2025-10-24T08:00 - 2025-10-24T17:00\n"
        + "A - 2025-10-25T08:00 - 2025-10-25T17:00\n",
        output.toString()
    );
  }

  @Test
  public void testCreateAllDayEventWithRepeatUntil() {
    Readable input = new StringReader(
        "create event \"A\" on 2025-10-15 repeats WS until 2025-10-25\n"
            + "print events from 2025-10-01T00:00 to 2025-11-01T00:00\n"
            + "exit\n"
    );

    run(input);

    assertEquals(
        "A - 2025-10-15T08:00 - 2025-10-15T17:00\n"
            + "A - 2025-10-18T08:00 - 2025-10-18T17:00\n"
            + "A - 2025-10-22T08:00 - 2025-10-22T17:00\n"
            + "A - 2025-10-25T08:00 - 2025-10-25T17:00\n",
        output.toString()
    );
  }

  @Test
  public void testInvalidCommand() {
    Readable input = new StringReader("go frick yourself\nexit\n");
    run(input);
    assertEquals("Unknown command" + System.lineSeparator(), output.toString());
  }

  @Test
  public void testInvalidCommand2() {
    Readable input = new StringReader("print lol\nexit\n");
    run(input);
    assertEquals("Unknown command" + System.lineSeparator(), output.toString());
  }

  @Test
  public void testInvalidCreateCommand() {
    Readable input = new StringReader(
        "create event A from 2025-01-01T00:00 to 2025-01-02T00:00 repeats W for 2 times\n"
            + "exit\n"
    );

    run(input);

    assertEquals(
        "Event in a series cannot span more than 24 hours" + System.lineSeparator(),
        output.toString()
    );
  }

  @Test
  public void testExportCommand() {
    Readable input = new StringReader(
        "create event A on 2025-10-01\n"
            + "export cal tmp/test.csv\n"
            + "exit\n"
    );

    run(input);

    try {
      String content = Files.readFile(new File("tmp/test.csv"));
      assertEquals(
          "Subject,Description,Start Date,Start Time,End Date,End Time\n"
              + "A,,01/10/2025,08:00 AM,01/10/2025,05:00 PM\n",
          content
      );
    } catch (Exception e) {
      assert false;
    }
  }

  private void run(Readable input) {
    new ControllerV1(input).go(model, view);
  }
}
