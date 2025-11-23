package controller.textual.commands;

import static org.junit.Assert.assertEquals;

import calendar.controller.textual.Command;
import calendar.controller.textual.commands.PrintCommand;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.view.textual.AppendableView;
import calendar.view.textual.View;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class to test PrintCommand.
 */
public class PrintCommandTest {
  private Model model;
  private View view;
  private TestAppendable output;

  /**
   * Initializes these fields before every test.
   */
  @Before
  public void setUp() {
    model = new ModelV1();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");
    model.createEvent(builder -> {
      builder.subject("subject1").startsAt(
              LocalDateTime.parse("2018-02-01T01:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2018-02-01T05:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(builder -> {
      builder.subject("subject4").startsAt(
              LocalDateTime.parse("2018-02-01T01:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2018-02-01T05:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(builder -> {
      builder.subject("subject2").startsAt(
              LocalDateTime.parse("2018-02-01T01:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2018-02-01T06:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(builder -> {
      builder.subject("subject3").startsAt(
              LocalDateTime.parse("2018-02-01T01:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2018-02-01T04:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    output = new TestAppendable();
    view = new AppendableView(output);
  }

  @Test
  public void testPrintingSameTimeEvents() {
    Command command = new PrintCommand(LocalDateTime.parse("2018-02-01T00:00"),
        LocalDateTime.parse("2018-02-02T00:00"));

    command.execute(model, view);

    List<String> items = output.getItems();

    assertEquals(4, items.size());
    assertEquals("subject3 - 2018-02-01T01:00 - 2018-02-01T04:00"
        + System.lineSeparator(), items.get(0));
    assertEquals("subject1 - 2018-02-01T01:00 - 2018-02-01T05:00"
        + System.lineSeparator(), items.get(1));
    assertEquals("subject4 - 2018-02-01T01:00 - 2018-02-01T05:00"
        + System.lineSeparator(), items.get(2));
    assertEquals("subject2 - 2018-02-01T01:00 - 2018-02-01T06:00"
        + System.lineSeparator(), items.get(3));
  }

  @Test
  public void testTailOverlap() {
    Command command = new PrintCommand(LocalDateTime.parse("2018-02-01T05:00"),
        LocalDateTime.parse("2018-02-01T06:00"));

    command.execute(model, view);

    List<String> items = output.getItems();

    assertEquals(3, items.size());
    assertEquals("subject1 - 2018-02-01T01:00 - 2018-02-01T05:00"
        + System.lineSeparator(), items.get(0));
    assertEquals("subject4 - 2018-02-01T01:00 - 2018-02-01T05:00"
        + System.lineSeparator(), items.get(1));
    assertEquals("subject2 - 2018-02-01T01:00 - 2018-02-01T06:00"
        + System.lineSeparator(), items.get(2));
  }

  @Test
  public void testHeadOverlap() {
    model = new ModelV1();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");
    model.createEvent(builder -> {
      builder.subject("subject1").startsAt(
              LocalDateTime.parse("2018-01-01T11:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2018-01-01T13:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(builder -> {
      builder.subject("subject2").startsAt(
              LocalDateTime.parse("2018-01-01T12:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2018-01-01T14:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    model.createEvent(builder -> {
      builder.subject("subject2").startsAt(
              LocalDateTime.parse("2018-01-01T13:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2018-01-01T14:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    Command command = new PrintCommand(LocalDateTime.parse("2018-01-01T10:00"),
        LocalDateTime.parse("2018-01-01T12:00"));

    command.execute(model, view);

    List<String> items = output.getItems();

    assertEquals(2, items.size());
    assertEquals("subject1 - 2018-01-01T11:00 - 2018-01-01T13:00"
        + System.lineSeparator(), items.get(0));
    assertEquals("subject2 - 2018-01-01T12:00 - 2018-01-01T14:00"
        + System.lineSeparator(), items.get(1));
  }

  static class TestAppendable implements Appendable {
    private final ArrayList<String> items;

    public TestAppendable() {
      this.items = new ArrayList<>();
    }

    public List<String> getItems() {
      return items;
    }

    @Override
    public Appendable append(CharSequence csq) throws IOException {
      items.add(csq.toString());
      return this;
    }

    @Override
    public Appendable append(CharSequence csq, int start, int end) throws IOException {
      return null;
    }

    @Override
    public Appendable append(char c) throws IOException {
      return null;
    }
  }
}
