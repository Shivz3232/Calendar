package controller.textual;

import static org.junit.Assert.assertEquals;

import calendar.controller.textual.ControllerV1;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.view.textual.AppendableView;
import calendar.view.textual.View;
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
    run("create event A from 2025-10-25T10:00 to 2025-10-25T14:00"
        + System.lineSeparator()
        + "print events on 2025-10-25"
        + System.lineSeparator());

    assertEquals(
        "A - 2025-10-25T10:00 - 2025-10-25T14:00"
        + System.lineSeparator(),
        output.toString()
    );
  }

  @Test
  public void testCreateEventWithRepetition() {
    run("create event A from 2025-10-15T10:00 to 2025-10-15T14:00 repeats WS for 3 times"
        + System.lineSeparator()
        + "print events from 2025-10-01T00:00 to 2025-11-01T00:00"
        +  System.lineSeparator());

    assertEquals(
        "A - 2025-10-15T10:00 - 2025-10-15T14:00"
            + System.lineSeparator()
            + "A - 2025-10-18T10:00 - 2025-10-18T14:00"
            + System.lineSeparator()
            + "A - 2025-10-22T10:00 - 2025-10-22T14:00"
            +  System.lineSeparator(),
        output.toString()
    );
  }

  @Test
  public void testCreateEventWithRepeatUntil() {
    run("create event A from 2025-10-15T10:00 to 2025-10-15T14:00 repeats WS until 2025-10-25"
        +  System.lineSeparator()
        + "print events from 2025-10-01T00:00 to 2025-11-01T00:00"
        +  System.lineSeparator());

    assertEquals(
        "A - 2025-10-15T10:00 - 2025-10-15T14:00"
            + System.lineSeparator()
            + "A - 2025-10-18T10:00 - 2025-10-18T14:00"
            + System.lineSeparator()
            + "A - 2025-10-22T10:00 - 2025-10-22T14:00"
            +  System.lineSeparator()
            + "A - 2025-10-25T10:00 - 2025-10-25T14:00"
            +  System.lineSeparator(),
        output.toString()
    );
  }

  @Test
  public void testCreateAllDayEvent() {
    run("create event A on 2025-10-25"
        + System.lineSeparator()
        + "print events on 2025-10-25"
        + System.lineSeparator());

    assertEquals(
        "A - 2025-10-25T08:00 - 2025-10-25T17:00"
        + System.lineSeparator(),
        output.toString()
    );
  }

  @Test
  public void testCreateAllDayEventWithRepetition() {
    run("create event A on 2025-10-19 repeats UMTWRFS for 7 times"
        + System.lineSeparator()
        + "print events from 2025-10-01T00:00 to 2025-11-01T00:00"
        + System.lineSeparator());

    assertEquals("A - 2025-10-19T08:00 - 2025-10-19T17:00"
            + System.lineSeparator()
            + "A - 2025-10-20T08:00 - 2025-10-20T17:00"
            + System.lineSeparator()
            + "A - 2025-10-21T08:00 - 2025-10-21T17:00"
            + System.lineSeparator()
            + "A - 2025-10-22T08:00 - 2025-10-22T17:00"
            + System.lineSeparator()
            + "A - 2025-10-23T08:00 - 2025-10-23T17:00"
            + System.lineSeparator()
            + "A - 2025-10-24T08:00 - 2025-10-24T17:00"
            + System.lineSeparator()
            + "A - 2025-10-25T08:00 - 2025-10-25T17:00"
            + System.lineSeparator(),
        output.toString()
    );
  }

  @Test
  public void testCreateAllDayEventWithRepeatUntil() {
    run("create event \"A\" on 2025-10-15 repeats WS until 2025-10-25"
        + System.lineSeparator()
        + "print events from 2025-10-01T00:00 to 2025-11-01T00:00"
        + System.lineSeparator());

    assertEquals(
        "A - 2025-10-15T08:00 - 2025-10-15T17:00"
            + System.lineSeparator()
            + "A - 2025-10-18T08:00 - 2025-10-18T17:00"
            +  System.lineSeparator()
            + "A - 2025-10-22T08:00 - 2025-10-22T17:00"
            + System.lineSeparator()
            + "A - 2025-10-25T08:00 - 2025-10-25T17:00"
            + System.lineSeparator(),
        output.toString()
    );
  }

  @Test
  public void testCopySingleEvent() {
    run("create event A from 2025-10-15T10:00 to 2025-10-15T14:00" + System.lineSeparator()
        + "create calendar --name test2 --timezone Asia/Kolkata" + System.lineSeparator()
        + "copy event A on 2025-10-15T10:00 --target test2 to 2025-10-11T11:00"
        + System.lineSeparator()
        + "use calendar --name test2" + System.lineSeparator()
        + "print events on 2025-10-11" + System.lineSeparator()
    );

    assertEquals(
        "A - 2025-10-11T11:00 - 2025-10-11T15:00" + System.lineSeparator(),
        output.toString()
    );
  }

  @Test
  public void testCopyEventsInRange() {
    run("create event A from 2025-10-15T10:00 to 2025-10-15T14:00" + System.lineSeparator()
        + "create event B from 2025-10-16T10:00 to 2025-10-16T14:00" + System.lineSeparator()
        + "create calendar --name test2 --timezone Asia/Kolkata" + System.lineSeparator()
        + "copy events between 2025-10-10 and 2025-10-20 --target test2 to 2025-10-11"
        + System.lineSeparator()
        + "use calendar --name test2" + System.lineSeparator()
        + "print events on 2025-10-11" + System.lineSeparator()
    );

    assertEquals(
        "A - 2025-10-11T19:30 - 2025-10-11T23:30" + System.lineSeparator()
            + "B - 2025-10-11T19:30 - 2025-10-11T23:30" + System.lineSeparator(),
        output.toString()
    );
  }

  @Test
  public void testCopyEventsOnDate() {
    run("create event A from 2025-10-15T10:00 to 2025-10-15T14:00" + System.lineSeparator()
        + "create event B from 2025-10-15T11:00 to 2025-10-15T12:00" + System.lineSeparator()
        + "create calendar --name test2 --timezone Asia/Kolkata" + System.lineSeparator()
        + "copy events on 2025-10-15 --target test2 to 2025-10-11"
        + System.lineSeparator()
        + "use calendar --name test2" + System.lineSeparator()
        + "print events on 2025-10-11" + System.lineSeparator()
    );

    assertEquals(
        "A - 2025-10-11T19:30 - 2025-10-11T23:30" + System.lineSeparator()
            + "B - 2025-10-11T20:30 - 2025-10-11T21:30" + System.lineSeparator(),
        output.toString()
    );
  }

  @Test
  public void testCopyPartOfSeries() {
    run("create event A from 2025-11-08T11:00 to 2025-11-08T12:00 repeats M for 3 times"
        + System.lineSeparator()
        + "create calendar --name test2 --timezone Asia/Kolkata" + System.lineSeparator()
        + "copy events between 2025-11-05 and 2025-11-20 --target test2 to 2025-12-11"
        + System.lineSeparator()
        + "use calendar --name test2" + System.lineSeparator()
        + "print events from 2025-12-01T00:00 to 2026-01-01T00:00" + System.lineSeparator()
    );

    assertEquals(
        "A - 2025-12-15T21:30 - 2025-12-15T22:30" + System.lineSeparator()
            + "A - 2025-12-22T21:30 - 2025-12-22T22:30" + System.lineSeparator(),
        output.toString()
    );
  }

  @Test
  public void testCopyingSeriesMakesThemSpanMoreThanOneDay() {
    run("create event A on 2025-11-08 repeats M for 3 times" + System.lineSeparator()
        + "create calendar --name test2 --timezone Asia/Kolkata" + System.lineSeparator()
        + "copy events between 2025-11-05 and 2025-11-20 --target test2 to 2025-12-11"
        + System.lineSeparator()
        + "use calendar --name test2" + System.lineSeparator()
        + "print events from 2025-12-01T00:00 to 2026-01-01T00:00" + System.lineSeparator()
    );

    assertEquals(
        "Event in series A spans multiple days" + System.lineSeparator(),
        output.toString()
    );
  }

  @Test
  public void testCopyingNonExistingEvent() {
    run("create calendar --name test2 --timezone Asia/Kolkata" + System.lineSeparator()
        + "copy event A on 2025-10-15T10:00 --target test2 to 2025-10-11T11:00"
        + System.lineSeparator()
        + "use calendar --name test2" + System.lineSeparator()
        + "print events from 2025-12-01T00:00 to 2026-01-01T00:00" + System.lineSeparator()
    );

    assertEquals(
        "Event not found" + System.lineSeparator(),
        output.toString()
    );
  }

  @Test
  public void testCopyEventMakesItClash() {
    run("create event A from 2025-10-15T10:00 to 2025-10-15T14:00" + System.lineSeparator()
        + "create calendar --name test2 --timezone Asia/Kolkata" + System.lineSeparator()
        + "copy event A on 2025-10-15T10:00 --target test2 to 2025-10-11T11:00"
        + System.lineSeparator()
        + "copy event A on 2025-10-15T10:00 --target test2 to 2025-10-11T11:00"
        + System.lineSeparator()
    );

    assertEquals(
        "Event A clashes with another event on 2025-10-11T11:00+05:30[Asia/Kolkata] "
            + "- 2025-10-11T15:00+05:30[Asia/Kolkata]"
            + System.lineSeparator(),
        output.toString()
    );
  }

  //    @Test
  //    public void testCopyMultipleEventsWithClash() {
  //      run("create calendar --name test2 --timezone Asia/Kolkata" + System.lineSeparator()
  //          + "create event A from 2025-10-15T10:00 to 2025-10-15T14:00" + System.lineSeparator()
  //          + "copy event A on 2025-10-15T10:00 --target test2 to 2025-10-15T19:30"
  //          + System.lineSeparator()
  //          + "create event B from 2025-10-15T09:00 to 2025-10-15T16:00" + System.lineSeparator()
  //          + "copy events on 2025-10-15 --target test2 to 2025-10-15"
  //          + "use calendar --name test2" + System.lineSeparator()
  //          + "print events from 2025-10-01T00:00 to 2025-11-01T00:00" + System.lineSeparator()
  //      );
  //
  //      assertEquals(
  //          "Event A clashes with another event on 2025-10-15T19:30+05:30[Asia/Kolkata] " +
  //              "- 2025-10-15T23:30+05:30[Asia/Kolkata]" + System.lineSeparator(),
  //          output.toString()
  //      );
  //    }

  @Test
  public void testInvalidCommand2() {
    run("print lol\n");
    assertEquals("Unknown command" + System.lineSeparator(), output.toString());
  }

  @Test
  public void testInvalidCommand3() {
    run("lol\n");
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

    new ControllerV1(model, view).go(input);
  }
}
