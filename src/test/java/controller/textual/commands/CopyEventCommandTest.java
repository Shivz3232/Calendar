package controller.textual.commands;

import static org.junit.Assert.assertEquals;

import calendar.controller.textual.Command;
import calendar.controller.textual.commands.CopyEventCommand;
import calendar.model.ModelV1;
import calendar.view.textual.AppendableView;
import calendar.view.textual.View;
import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;

/**
 * A Junit test class to test the CopyEventCommand class.
 */
public class CopyEventCommandTest {
  private MockModel model;
  private View view;
  private Command command;

  /**
   * Sets up a mock model and view.
   */
  @Before
  public void setUp() {
    model = new MockModel();
    view = new AppendableView(System.out);
  }

  @Test
  public void testIfArgumentsAreCorrect() {
    LocalDateTime startsAt = LocalDateTime.of(2020, 1, 1, 0, 0);
    LocalDateTime targetTimestamp = LocalDateTime.of(2020, 1, 1, 0, 0);

    command = new CopyEventCommand("subject", startsAt, "calendar", targetTimestamp);

    command.execute(model, view);

    assertEquals("subject", model.subject);
    assertEquals(startsAt, model.startsAt);
    assertEquals("calendar", model.targetCalendarName);
    assertEquals(targetTimestamp, model.targetStartsAt);
  }

  private static class MockModel extends ModelV1 {
    public String subject;
    public LocalDateTime startsAt;
    public String targetCalendarName;
    public LocalDateTime targetStartsAt;

    @Override
    public void copyEvent(String subject, LocalDateTime startsAt, String targetCalendarName,
                          LocalDateTime targetStartsAt) {
      this.subject = subject;
      this.startsAt = startsAt;
      this.targetCalendarName = targetCalendarName;
      this.targetStartsAt = targetStartsAt;
    }
  }
}
