package controller.textual.commands;

import static org.junit.Assert.assertEquals;

import calendar.controller.textual.Command;
import calendar.controller.textual.commands.ShowStatusCommand;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.view.textual.AppendableView;
import calendar.view.textual.View;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.TimeZone;
import org.junit.Before;
import org.junit.Test;

/**
 * A test class to test ShowStatusCommand test.
 */
public class ShowStatusCommandTest {
  private Model model;
  private View view;
  private TestAppendable output;

  /**
   * Initializes the fields before every test.
   */
  @Before
  public void setUp() {
    model = new ModelV1();
    output = new TestAppendable();
    view = new AppendableView(output);

    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");
    model.createEvent(builder -> {
      builder.subject("Meeting").startsAt(
              LocalDateTime.parse("2025-05-05T10:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00").atZone(TimeZone.getDefault().toZoneId()));
    });
  }

  @Test
  public void testBusyAtEventStart() {
    Command command = new ShowStatusCommand(LocalDateTime.parse("2025-05-05T10:00"));
    command.execute(model, view);

    List<String> items = output.getItems();
    assertEquals(1, items.size());
    assertEquals("busy" + System.lineSeparator(), items.get(0));
  }

  @Test
  public void testBusyDuringEvent() {
    Command command = new ShowStatusCommand(LocalDateTime.parse("2025-05-05T10:30"));
    command.execute(model, view);

    List<String> items = output.getItems();
    assertEquals(1, items.size());
    assertEquals("busy" + System.lineSeparator(), items.get(0));
  }

  @Test
  public void testAvailableAtEventEnd() {
    Command command = new ShowStatusCommand(LocalDateTime.parse("2025-05-05T11:00"));
    command.execute(model, view);

    List<String> items = output.getItems();
    assertEquals(1, items.size());
    assertEquals("available" + System.lineSeparator(), items.get(0));
  }

  @Test
  public void testAvailableBeforeEvent() {
    Command command = new ShowStatusCommand(LocalDateTime.parse("2025-05-05T09:00"));
    command.execute(model, view);

    List<String> items = output.getItems();
    assertEquals(1, items.size());
    assertEquals("available" + System.lineSeparator(), items.get(0));
  }

  @Test
  public void testAvailableAfterEvent() {
    Command command = new ShowStatusCommand(LocalDateTime.parse("2025-05-05T12:00"));
    command.execute(model, view);

    List<String> items = output.getItems();
    assertEquals(1, items.size());
    assertEquals("available" + System.lineSeparator(), items.get(0));
  }

  @Test
  public void testBusyWithMultipleEvents() {
    model.createEvent(builder -> {
      builder.subject("Lunch")
          .startsAt(LocalDateTime.parse("2025-05-05T12:00").atZone(TimeZone.getDefault()
              .toZoneId()))
          .endsAt(LocalDateTime.parse("2025-05-05T13:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    Command command = new ShowStatusCommand(LocalDateTime.parse("2025-05-05T12:30"));
    command.execute(model, view);

    List<String> items = output.getItems();
    assertEquals(1, items.size());
    assertEquals("busy" + System.lineSeparator(), items.get(0));
  }

  @Test
  public void testBusyWithEventSeries() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);
    weekdays.add(DayOfWeek.WEDNESDAY);

    model.createEventSeries(builder -> {
      builder.subject("Standup").startsAt(
              LocalDateTime.parse("2025-05-05T09:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2025-05-05T09:15").atZone(TimeZone.getDefault().toZoneId()));
    }, weekdays, 4);

    Command command = new ShowStatusCommand(LocalDateTime.parse("2025-05-07T09:10"));
    command.execute(model, view);

    List<String> items = output.getItems();
    assertEquals(1, items.size());
    assertEquals("busy" + System.lineSeparator(), items.get(0));
  }

  @Test
  public void testAvailableOnDifferentDay() {
    Command command = new ShowStatusCommand(LocalDateTime.parse("2025-05-06T10:30"));
    command.execute(model, view);

    List<String> items = output.getItems();
    assertEquals(1, items.size());
    assertEquals("available" + System.lineSeparator(), items.get(0));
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