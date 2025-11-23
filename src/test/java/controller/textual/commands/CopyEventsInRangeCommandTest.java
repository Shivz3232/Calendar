package controller.textual.commands;

import static org.junit.Assert.assertEquals;

import calendar.controller.textual.Command;
import calendar.controller.textual.commands.CopyEventsInRangeCommand;
import calendar.model.ModelV1;
import calendar.view.textual.AppendableView;
import calendar.view.textual.View;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;

/**
 * A Junit test class to test the CopyEventsInRangeCommand.
 */
public class CopyEventsInRangeCommandTest {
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
    LocalDateTime endsAt = LocalDateTime.of(2020, 1, 1, 1, 0);
    LocalDate targetTimestamp = LocalDate.of(2020, 1, 1);

    command = new CopyEventsInRangeCommand(
        startsAt,
        endsAt,
        "calendar",
        targetTimestamp
    );

    command.execute(model, view);

    assertEquals(startsAt, model.startsAt);
    assertEquals(endsAt, model.endsAt);
    assertEquals("calendar", model.targetCalendarName);
    assertEquals(targetTimestamp, model.targetStartsAt);
  }

  private static class MockModel extends ModelV1 {
    public LocalDateTime startsAt;
    public LocalDateTime endsAt;
    public String targetCalendarName;
    public LocalDate targetStartsAt;

    @Override
    public void copyEvents(LocalDateTime startsAt, LocalDateTime endsAt, String targetCalendarName,
                           LocalDate targetStartsAt) {
      this.startsAt = startsAt;
      this.endsAt = endsAt;
      this.targetCalendarName = targetCalendarName;
      this.targetStartsAt = targetStartsAt;
    }
  }
}
