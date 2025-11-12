package controller.commands;

import calendar.controller.Command;
import calendar.controller.commands.EditCalendarCommand;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.view.AppendableView;
import calendar.view.View;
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
}
