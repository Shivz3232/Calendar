package controller;

import static org.junit.Assert.assertEquals;

import calendar.controller.ControllerV1;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.view.AppendableView;
import calendar.view.View;
import java.io.StringReader;
import org.junit.Before;
import org.junit.Test;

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
    run("create event A from 2025-10-25T10:00 to 2025-10-25T14:00\n"
        + "print events on 2025-10-25\n");

    assertEquals(
        "A - 2025-10-25T10:00 - 2025-10-25T14:00\n",
        output.toString()
    );
  }

  @Test
  public void testCreateEventWithRepetition() {
    run("create event A from 2025-10-15T10:00 to 2025-10-15T14:00 repeats WS for 3 times\n"
        + "print events from 2025-10-01T00:00 to 2025-11-01T00:00\n");

    assertEquals(
        "A - 2025-10-15T10:00 - 2025-10-15T14:00\n"
            + "A - 2025-10-18T10:00 - 2025-10-18T14:00\n"
            + "A - 2025-10-22T10:00 - 2025-10-22T14:00\n",
        output.toString()
    );
  }

  @Test
  public void testCreateEventWithRepeatUntil() {
    run("create event A from 2025-10-15T10:00 to 2025-10-15T14:00 repeats WS until 2025-10-25\n"
        + "print events from 2025-10-01T00:00 to 2025-11-01T00:00\n");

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
    run("create event A on 2025-10-25\n"
        + "print events on 2025-10-25\n");

    assertEquals(
        "A - 2025-10-25T08:00 - 2025-10-25T17:00\n",
        output.toString()
    );
  }

  @Test
  public void testCreateAllDayEventWithRepetition() {
    run("create event A on 2025-10-19 repeats UMTWRFS for 7 times\n"
        + "print events from 2025-10-01T00:00 to 2025-11-01T00:00\n");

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
    run("create event \"A\" on 2025-10-15 repeats WS until 2025-10-25\n"
        + "print events from 2025-10-01T00:00 to 2025-11-01T00:00\n");

    assertEquals(
        "A - 2025-10-15T08:00 - 2025-10-15T17:00\n"
            + "A - 2025-10-18T08:00 - 2025-10-18T17:00\n"
            + "A - 2025-10-22T08:00 - 2025-10-22T17:00\n"
            + "A - 2025-10-25T08:00 - 2025-10-25T17:00\n",
        output.toString()
    );
  }

  @Test
  public void testInvalidCommand2() {
    run("print lol\n");
    assertEquals("Unknown command" + System.lineSeparator(), output.toString());
  }

  @Test
  public void testInvalidCreateCommand() {
    run("create event A from 2025-01-01T00:00 to 2025-01-02T00:00 repeats W for 2 times\n");

    assertEquals(
        "Event in a series cannot span more than 24 hours" + System.lineSeparator(),
        output.toString()
    );
  }

  private void run(String commands) {
    Readable input = new StringReader(
        "create calendar --name test --timezone America/New_York" + System.lineSeparator()
            + "use calendar --name test" + System.lineSeparator()
            + commands
            + "exit" + System.lineSeparator()
    );

    new ControllerV1(input).go(model, view);
  }
}
