package controller.textual.parser;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

import calendar.controller.textual.Command;
import calendar.controller.textual.Parser;
import calendar.controller.textual.parser.EditEventCommandParser;
import calendar.model.Event;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.view.textual.AppendableView;
import calendar.view.textual.View;
import java.io.StringReader;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Scanner;
import java.util.TimeZone;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class to test EditCommandParser.
 */
public class EditEventCommandParserTest {
  private Parser parser;

  private Model model;
  private View view;

  /**
   * Initializes given fields before every test.
   */
  @Before
  public void setUp() {
    parser = new EditEventCommandParser();

    model = new ModelV1();
    view = new AppendableView(System.out);
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");
  }

  @Test
  public void testParseEditEventCommand() {
    Readable input = new StringReader(
        "event subject Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with Important Meeting\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
  }

  @Test
  public void testParseEditEventsCommand() {
    Readable input = new StringReader(
        "events subject Meeting from 2025-05-05T10:00 with Important Meeting\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
  }

  @Test
  public void testParseEditSeriesCommand() {
    Readable input = new StringReader(
        "series subject Meeting from 2025-05-05T10:00 with Important Meeting\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
  }

  @Test
  public void testParseEditStartTime() {
    Readable input = new StringReader(
        "event start Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with 2025-05-05T10:30\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
  }

  @Test
  public void testParseEditEndTime() {
    Readable input = new StringReader(
        "event end Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with 2025-05-05T11:30\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
  }

  @Test
  public void testParseEditDescription() {
    Readable input = new StringReader(
        "event description Meeting from 2025-05-05T10:00 "
            + "to 2025-05-05T11:00 with New description\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
  }

  @Test
  public void testParseEditWithQuotedSubject() {
    Readable input = new StringReader(
        "event subject \"Team Meeting\" from 2025-05-05T10:00 "
            + "to 2025-05-05T11:00 with \"Sprint Planning\"\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
  }

  @Test
  public void testMalformedCommandMissingWith() {
    Readable input = new StringReader(
        "event subject Meeting from 2025-05-05T10:00 to 2025-05-05T11:00\n");
    assertNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void testMalformedCommandMissingFrom() {
    Readable input = new StringReader(
        "event subject Meeting to 2025-05-05T11:00 with Important\n");
    assertNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void testMalformedCommandInvalidProperty() {
    Readable input = new StringReader(
        "event invalidprop Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with Value\n");

    try {
      parser.parse(new Scanner(input));
      fail("Should throw for invalid property");
    } catch (IllegalArgumentException e) {
      assertEquals("Invalid property: invalidprop", e.getMessage());
    }
  }

  @Test
  public void testMalformedCommandInvalidDateFormat() {
    Readable input = new StringReader(
        "event subject Meeting from 2025/05/05T10:00 to 2025-05-05T11:00 with Important\n");
    assertNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void testMalformedCommandMissingTo() {
    Readable input = new StringReader(
        "event subject Meeting from 2025-05-05T10:00 with Important\n");
    assertNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void editSubjectExecutes() {
    ZonedDateTime s = ZonedDateTime.of(2025, 5, 5, 10, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime e = s.plusHours(1);
    model.createEvent(b -> b.subject("Meeting").startsAt(s).endsAt(e));

    Command cmd = parser.parse(new Scanner(new StringReader(
        "event subject Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with Important\n")));
    assertNotNull(cmd);
    cmd.execute(model, view);

    List<Event> evs = model.filterEvents(x -> x.startsAt().isEqual(s));
    assertEquals(1, evs.size());
    assertEquals("Important", evs.get(0).subject());
  }

  @Test
  public void editStartExecutes() {
    ZonedDateTime s = ZonedDateTime.of(2025, 8, 1, 10, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime e = s.plusHours(1);
    model.createEvent(b -> b.subject("Meet").startsAt(s).endsAt(e));

    Command cmd = parser.parse(new Scanner(new StringReader(
        "event start Meet from 2025-08-01T10:00 to 2025-08-01T11:00 with 2025-08-01T10:30\n")));
    assertNotNull(cmd);
    cmd.execute(model, view);

    List<Event> evs = model.filterEvents(x -> "Meet".equals(x.subject()));
    assertEquals(1, evs.size());
    assertEquals(30, evs.get(0).startsAt().getMinute());
  }

  @Test
  public void editEndExecutes() {
    ZonedDateTime s = ZonedDateTime.of(2025, 9, 1, 14, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime e = s.plusHours(1);
    model.createEvent(b -> b.subject("MeetE").startsAt(s).endsAt(e));

    Command cmd = parser.parse(new Scanner(new StringReader(
        "event end MeetE from 2025-09-01T14:00 to 2025-09-01T15:00 with 2025-09-01T15:30\n")));
    assertNotNull(cmd);
    cmd.execute(model, view);

    List<Event> evs = model.filterEvents(x -> "MeetE".equals(x.subject()));
    assertEquals(1, evs.size());
    assertEquals(30, evs.get(0).endsAt().getMinute());
  }

  @Test
  public void editDescriptionExecutes() {
    ZonedDateTime s = ZonedDateTime.of(2025, 10, 1, 9, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime e = s.plusHours(1);
    model.createEvent(b -> b.subject("Desc").startsAt(s).endsAt(e).description("old"));

    Command cmd = parser.parse(new Scanner(new StringReader(
        "event description Desc from 2025-10-01T09:00 to 2025-10-01T10:00 with new\n")));
    assertNotNull(cmd);
    cmd.execute(model, view);

    List<Event> evs = model.filterEvents(x -> x.startsAt().isEqual(s));
    assertEquals(1, evs.size());
    assertEquals("new", evs.get(0).description());
  }

  @Test
  public void editLocationExecutes() {
    ZonedDateTime s = ZonedDateTime.of(2025, 11, 1, 13, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime e = s.plusHours(1);
    model.createEvent(b -> b.subject("Loc").startsAt(s).endsAt(e));

    Command cmd = parser.parse(new Scanner(new StringReader(
        "event location Loc from 2025-11-01T13:00 to 2025-11-01T14:00 with online\n")));
    assertNotNull(cmd);
    cmd.execute(model, view);

    List<Event> evs = model.filterEvents(x -> x.startsAt().isEqual(s));
    assertEquals(1, evs.size());
    assertEquals("online", evs.get(0).location().toString().toLowerCase());
  }

  @Test
  public void editStatusExecutes() {
    ZonedDateTime s = ZonedDateTime.of(2025, 12, 1, 16, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime e = s.plusHours(1);
    model.createEvent(b -> b.subject("Stat").startsAt(s).endsAt(e));

    Command cmd = parser.parse(new Scanner(new StringReader(
        "event status Stat from 2025-12-01T16:00 to 2025-12-01T17:00 with private\n")));
    assertNotNull(cmd);
    cmd.execute(model, view);

    List<Event> evs = model.filterEvents(x -> x.startsAt().isEqual(s));
    assertEquals(1, evs.size());
    assertEquals("private", evs.get(0).status().toString().toLowerCase());
  }

  @Test
  public void editSubjectWithQuotedInputExecutes() {
    ZonedDateTime s = ZonedDateTime.of(2026, 1, 2, 10, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime e = s.plusHours(1);
    model.createEvent(b -> b.subject("Team Standup").startsAt(s).endsAt(e));

    Command cmd = parser.parse(new Scanner(new StringReader(
        "event subject \"Team Standup\" from 2026-01-02T10:00 to 2026-01-02T11:00 with Team Sync"
            + System.lineSeparator())));
    assertNotNull(cmd);
    cmd.execute(model, view);

    List<Event> evs = model.filterEvents(x -> x.startsAt().isEqual(s));
    assertEquals(1, evs.size());
    assertEquals("Team Sync", evs.get(0).subject());
  }

  @Test
  public void editSubjectWithSingleCharQuotedExecutes() {
    ZonedDateTime s = ZonedDateTime.of(2026, 2, 1, 9, 0, 0, 0, ZoneId.of("America/New_York"));
    ZonedDateTime e = s.plusHours(1);
    model.createEvent(b -> b.subject("X").startsAt(s).endsAt(e));

    Command cmd = parser.parse(new Scanner(new StringReader(
        "event subject \"X\" from 2026-02-01T09:00 to 2026-02-01T10:00 with Y"
            + System.lineSeparator())));
    assertNotNull(cmd);
    cmd.execute(model, view);

    List<Event> evs = model.filterEvents(x -> x.startsAt().isEqual(s));
    assertEquals(1, evs.size());
    assertEquals("Y", evs.get(0).subject());
  }
}