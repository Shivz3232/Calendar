package controller;

import static org.junit.Assert.assertEquals;

import calendar.controller.Controller;
import calendar.controller.IController;
import calendar.model.IModel;
import calendar.model.Model;
import java.io.IOException;
import java.io.StringReader;
import org.junit.Before;
import org.junit.Test;

public class ControllerTest {
  private IModel model;
  private Appendable output;

  @Before
  public void setUp() {
    model = new Model();
    output = new StringBuilder();
  }

  @Test
  public void testCreateEvent() {
    Readable input = new StringReader(
        "create event A from 2025-10-25T10:00 to 2025-10-25T14:00\n" +
          "print events on 2025-10-25\n" +
          "exit\n"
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
        "create event A from 2025-10-15T10:00 to 2025-10-15T14:00 repeats WS for 3 times\n" +
          "print events from 2025-10-01T00:00 to 2025-11-01T00:00\n" +
          "exit\n"
    );

    run(input);

    assertEquals(
        "A - 2025-10-15T10:00 - 2025-10-15T14:00\n" +
            "A - 2025-10-18T10:00 - 2025-10-18T14:00\n" +
            "A - 2025-10-22T10:00 - 2025-10-22T14:00\n",
        output.toString()
    );
  }

  @Test
  public void testCreateEventWithRepeatUntil() {
    Readable input = new StringReader(
        "create event A from 2025-10-15T10:00 to 2025-10-15T14:00 repeats WS until 2025-10-25\n" +
          "print events from 2025-10-01T00:00 to 2025-11-01T00:00\n" +
          "exit\n"
    );

    run(input);

    assertEquals(
        "A - 2025-10-15T10:00 - 2025-10-15T14:00\n" +
            "A - 2025-10-18T10:00 - 2025-10-18T14:00\n" +
            "A - 2025-10-22T10:00 - 2025-10-22T14:00\n" +
            "A - 2025-10-25T10:00 - 2025-10-25T14:00\n",
        output.toString()
    );
  }

  @Test
  public void testCreateAllDayEvent() {
    Readable input = new StringReader(
        "create event A on 2025-10-25\n" +
            "print events on 2025-10-25\n" +
            "exit\n"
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
        "create event A on 2025-10-15 repeats WS for 3 times\n" +
        "print events from 2025-10-01T00:00 to 2025-11-01T00:00\n" +
        "exit\n"
    );

    run(input);

    assertEquals(
        "A - 2025-10-15T08:00 - 2025-10-15T17:00\n" +
            "A - 2025-10-18T08:00 - 2025-10-18T17:00\n" +
            "A - 2025-10-22T08:00 - 2025-10-22T17:00\n",
        output.toString()
    );
  }

  @Test
  public void testCreateAllDayEventWithRepeatUntil() {
    Readable input = new StringReader(
        "create event A on 2025-10-15 repeats WS until 2025-10-25\n" +
            "print events from 2025-10-01T00:00 to 2025-11-01T00:00\n" +
            "exit\n"
    );

    run(input);

    assertEquals(
        "A - 2025-10-15T08:00 - 2025-10-15T17:00\n" +
            "A - 2025-10-18T08:00 - 2025-10-18T17:00\n" +
            "A - 2025-10-22T08:00 - 2025-10-22T17:00\n" +
            "A - 2025-10-25T08:00 - 2025-10-25T17:00\n",
        output.toString()
    );
  }

  @Test
  public void testInvalidCommand() {
    Readable input = new StringReader("go frick yourself\nexit\n");
    run(input);
    assertEquals("Unknown command\n", output.toString());
  }

  @Test
  public void testInvalidCreateCommand() {
    Readable input = new StringReader(
        "create event A from 2025-01-01T00:00 to 2025-01-02T00:00 repeats W for 2 times\n" +
          "exit\n"
    );

    run(input);

    assertEquals(
        "Event in a series cannot span more than 24 hours\n",
        output.toString()
    );
  }

  private void run(Readable input) {
    try {
      new Controller(input, output).go(model);
    } catch (Exception e) {
      assert false;
    }
  }
}
