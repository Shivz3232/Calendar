package controller.textual.commands;

import static org.junit.Assert.assertEquals;

import calendar.controller.textual.Command;
import calendar.controller.textual.commands.EditCalendarCommand;
import calendar.model.Event;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.view.textual.AppendableView;
import calendar.view.textual.View;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.TimeZone;
import org.junit.Before;
import org.junit.Test;

/**
 * A JUnit test class to test the EditCalendarCommand class.
 */
public class EditCalendarCommandTest {
  private Model model;
  private View view;

  /**
   * Initialize these fields before every test.
   */
  @Before
  public void setUp() {
    model = new ModelV1();
    view = new AppendableView(System.out);

    model.createCalendar("Work", TimeZone.getTimeZone("America/New_York"));
    model.createCalendar("Personal", TimeZone.getTimeZone("America/Los_Angeles"));
  }

  @Test
  public void testRenameCalendarSuccess() {
    Command cmd = new EditCalendarCommand("Work", "name", "Work_2026");
    try {
      cmd.execute(model, view);
      model.useCalendar("Work_2026");
      assert true;
    } catch (IllegalArgumentException e) {
      assert false;
    }
  }

  @Test
  public void testRenameCalendarNonExistent() {
    Command cmd = new EditCalendarCommand("DoesNotExist", "name", "Whatever");
    try {
      cmd.execute(model, view);
      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    }
  }

  @Test
  public void testRenameCalendarEmptyName() {
    Command cmd = new EditCalendarCommand("Whatever", "name", "");
    try {
      cmd.execute(model, view);
    } catch (IllegalArgumentException e) {
      assert true;
    }
  }

  @Test
  public void testRenameCalendarToExistingNameFails() {
    Command cmd = new EditCalendarCommand("Work", "name", "Personal");
    try {
      cmd.execute(model, view);
      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    }
  }

  @Test
  public void testChangeTimezoneSuccess() {
    Command cmd = new EditCalendarCommand("Work", "timezone", "America/Chicago");
    try {
      cmd.execute(model, view);
      assert true;
    } catch (IllegalArgumentException e) {
      assert false;
    }
  }

  @Test
  public void testChangeTimezoneInvalidValue() {
    Command cmd = new EditCalendarCommand("Work", "timezone", "Invalid/Zone");
    try {
      cmd.execute(model, view);
      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    }
  }

  @Test
  public void testChangeTimezoneNonExistentCalendar() {
    Command cmd = new EditCalendarCommand("Ghost", "timezone", "America/Denver");
    try {
      cmd.execute(model, view);
      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    }
  }

  @Test
  public void testInvalidPropertyRejected() {
    Command cmd = new EditCalendarCommand("Work", "color", "blue");
    try {
      cmd.execute(model, view);
      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    }
  }

  @Test
  public void testRenameCalendarEmptyNewNameThrows() {
    Command cmd = new EditCalendarCommand("Work", "name", "   ");
    try {
      cmd.execute(model, view);
      assert false;
    } catch (IllegalArgumentException e) {
      assertEquals("New calendar name cannot be empty.", e.getMessage());
    }
  }

  @Test
  public void testChangeTimezoneInvalidIdThrows() {
    Command cmd = new EditCalendarCommand("Work", "timezone", "Invalid/Zone");
    try {
      cmd.execute(model, view);
      assert false;
    } catch (IllegalArgumentException e) {
      assertEquals("Invalid time zone: Invalid/Zone", e.getMessage());
    }
  }

  @Test
  public void testRenameCalendarActuallyRenamesAndActiveFollows() {
    model.useCalendar("Work");

    Command cmd = new EditCalendarCommand("Work", "name", "Work_2027");
    cmd.execute(model, view);

    model.useCalendar("Work_2027");

    try {
      model.useCalendar("Work");
      assert false;
    } catch (IllegalArgumentException expected) {
      assert true;
    }
  }

  @Test
  public void testChangeTimezoneActuallyUpdatesVisibleTimes() {
    model.useCalendar("Work");

    ZonedDateTime nyStart = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0,
                                              ZoneId.of("America/New_York"));
    ZonedDateTime nyEnd   = ZonedDateTime.of(2025, 5, 5, 11, 0, 0, 0,
                                              ZoneId.of("America/New_York"));
    model.createEvent(b -> b.subject("TZCheck").startsAt(nyStart).endsAt(nyEnd));

    Command cmd = new EditCalendarCommand("Work", "timezone", "America/Los_Angeles");
    cmd.execute(model, view);

    List<Event> events = model.filterEvents(e -> "TZCheck".equals(e.subject()));
    assertEquals(1, events.size());
    assertEquals(ZoneId.of("America/Los_Angeles"), events.get(0).startsAt().getZone());
    assertEquals(7, events.get(0).startsAt().getHour());
    assertEquals(8, events.get(0).endsAt().getHour());
  }
}
