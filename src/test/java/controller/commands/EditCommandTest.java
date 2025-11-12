package controller.commands;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import calendar.controller.Command;
import calendar.controller.Parser;
import calendar.controller.commands.EditEventCommand;
import calendar.controller.commands.EditProperty;
import calendar.controller.commands.EditScope;
import calendar.controller.parser.EditEventCommandParser;
import calendar.model.Event;
import calendar.model.EventV1;
import calendar.model.Location;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.model.Status;
import calendar.view.AppendableView;
import calendar.view.View;
import java.io.IOException;
import java.io.StringReader;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class to test EditCommand.
 */
public class EditCommandTest {
  private Model model;
  private View view;
  private TestAppendable output;
  private Parser parser;

  /**
   * Initializes these fields before every test.
   */
  @Before
  public void setUp() {
    model = new ModelV1();
    output = new TestAppendable();
    view = new AppendableView(output);
    parser = new EditEventCommandParser();
  }

  @Test
  public void testEditSingleEventSubject() {
    model.createEvent(builder -> {
      builder.subject("Meeting")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    });

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Meeting")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.SINGLE, EditProperty.SUBJECT,
        targetEvent, "Important Meeting");
    command.execute(model, view);

    List<Event> events = model.filterEvents(event ->
        event.startsAt().equals(LocalDateTime.parse("2025-05-05T10:00")));
    assertEquals(1, events.size());
    assertEquals("Important Meeting", events.get(0).subject());
  }

  @Test
  public void testEditSingleEventStartTime() {
    model.createEvent(builder -> {
      builder.subject("Meeting")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    });

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Meeting")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.SINGLE, EditProperty.START,
        targetEvent, "2025-05-05T10:30");
    command.execute(model, view);

    List<Event> events = model.filterEvents(event ->
        event.subject().equals("Meeting"));
    assertEquals(1, events.size());
    assertEquals(LocalDateTime.parse("2025-05-05T10:30"), events.get(0).startsAt());
  }

  @Test
  public void testEditSingleEventEndTime() {
    model.createEvent(builder -> {
      builder.subject("Meeting")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    });

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Meeting")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.SINGLE, EditProperty.END,
        targetEvent, "2025-05-05T11:30");
    command.execute(model, view);

    List<Event> events = model.filterEvents(event ->
        event.subject().equals("Meeting"));
    assertEquals(1, events.size());
    assertEquals(LocalDateTime.parse("2025-05-05T11:30"), events.get(0).endsAt());
  }

  @Test
  public void testEditSingleEventDescription() {
    model.createEvent(builder -> {
      builder.subject("Meeting")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"))
          .description("Description");
    });

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Meeting")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"))
        .description("Description");
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.SINGLE, EditProperty.DESCRIPTION,
        targetEvent, "New Description");
    command.execute(model, view);

    List<Event> events = model.filterEvents(event ->
        event.subject().equals("Meeting"));
    assertEquals(1, events.size());
    assertEquals("New Description", events.get(0).description());
  }

  @Test
  public void testEditEventsForwardSubject() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);
    weekdays.add(DayOfWeek.WEDNESDAY);

    model.createEventSeries(builder -> {
      builder.subject("First")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    }, weekdays, 6);

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("First")
        .startsAt(LocalDateTime.parse("2025-05-12T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-12T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.FORWARD, EditProperty.SUBJECT,
        targetEvent, "Second");
    command.execute(model, view);

    List<Event> firstEvents = model.filterEvents(event ->
        event.subject().equals("First"));
    List<Event> secondEvents = model.filterEvents(event ->
        event.subject().equals("Second"));

    assertEquals(2, firstEvents.size());
    assertEquals(4, secondEvents.size());
  }

  @Test
  public void testEditSeriesSubject() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);
    weekdays.add(DayOfWeek.WEDNESDAY);

    model.createEventSeries(builder -> {
      builder.subject("First")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    }, weekdays, 6);

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("First")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.SERIES, EditProperty.SUBJECT,
        targetEvent, "Updated");
    command.execute(model, view);

    List<Event> events = model.filterEvents(event ->
        event.subject().equals("Updated"));
    assertEquals(6, events.size());
  }

  @Test
  public void testEditEventsForwardStartTime() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);
    weekdays.add(DayOfWeek.WEDNESDAY);

    model.createEventSeries(builder -> {
      builder.subject("Meeting")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    }, weekdays, 4);

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Meeting")
        .startsAt(LocalDateTime.parse("2025-05-12T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-12T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.FORWARD, EditProperty.START,
        targetEvent, "2025-05-12T10:30");
    command.execute(model, view);

    List<Event> events = model.filterEvents(event ->
        event.subject().equals("Meeting"));
    assertEquals(4, events.size());

    Event may12Event = model.filterEvents(event ->
            event.startsAt().toLocalDate().equals(LocalDate.of(2025, 5, 12)))
        .get(0);
    assertEquals(LocalDateTime.parse("2025-05-12T10:30"), may12Event.startsAt());

    Event may14Event = model.filterEvents(event ->
            event.startsAt().toLocalDate().equals(LocalDate.of(2025, 5, 14)))
        .get(0);
    assertEquals(LocalDateTime.parse("2025-05-14T10:30"), may14Event.startsAt());
  }

  @Test
  public void testEditEventNotFound() {
    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("NonExistent")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.SINGLE, EditProperty.SUBJECT,
        targetEvent, "New");

    try {
      command.execute(model, view);
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Event not found", e.getMessage());
    }
  }

  @Test
  public void testEditSingleEventCreatesConflict() {
    model.createEvent(builder -> {
      builder.subject("Event1")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    });

    model.createEvent(builder -> {
      builder.subject("Event2")
          .startsAt(LocalDateTime.parse("2025-05-05T14:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T15:00"));
    });

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Event2")
        .startsAt(LocalDateTime.parse("2025-05-05T14:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T15:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.SINGLE, EditProperty.SUBJECT,
        targetEvent, "Event1");

    command.execute(model, view);

    targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Event1")
        .startsAt(LocalDateTime.parse("2025-05-05T14:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T15:00"));
    targetEvent = targetBuilder.build();

    Command command2 = new EditEventCommand(EditScope.SINGLE, EditProperty.START,
        targetEvent, "2025-05-05T10:00");

    command2.execute(model, view);

    targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Event1")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T15:00"));
    targetEvent = targetBuilder.build();

    Command command3 = new EditEventCommand(EditScope.SINGLE, EditProperty.END,
        targetEvent, "2025-05-05T11:00");

    try {
      command3.execute(model, view);
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Event with same subject, start, and end already exists", e.getMessage());
    }
  }

  @Test
  public void testEditEventsForwardCreatesConflict() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);
    weekdays.add(DayOfWeek.WEDNESDAY);

    model.createEventSeries(builder -> {
      builder.subject("Meeting")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    }, weekdays, 4);

    model.createEvent(builder -> {
      builder.subject("Conflict")
          .startsAt(LocalDateTime.parse("2025-05-12T14:00"))
          .endsAt(LocalDateTime.parse("2025-05-12T15:00"));
    });

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Meeting")
        .startsAt(LocalDateTime.parse("2025-05-12T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-12T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command1 = new EditEventCommand(EditScope.FORWARD, EditProperty.SUBJECT,
        targetEvent, "Conflict");
    command1.execute(model, view);

    targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Conflict")
        .startsAt(LocalDateTime.parse("2025-05-12T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-12T11:00"));
    targetEvent = targetBuilder.build();

    Command command2 = new EditEventCommand(EditScope.FORWARD, EditProperty.END,
        targetEvent, "2025-05-12T15:00");
    command2.execute(model, view);

    targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Conflict")
        .startsAt(LocalDateTime.parse("2025-05-12T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-12T15:00"));
    targetEvent = targetBuilder.build();

    Command command3 = new EditEventCommand(EditScope.FORWARD, EditProperty.START,
        targetEvent, "2025-05-12T14:00");

    try {
      command3.execute(model, view);
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Edit would create event with same subject, start, and end as existing event",
          e.getMessage());
    }
  }

  @Test
  public void testEditEventsForwardSubjectCreatesConflict() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);
    weekdays.add(DayOfWeek.WEDNESDAY);

    model.createEventSeries(builder -> {
      builder.subject("Series1")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    }, weekdays, 4);

    model.createEventSeries(builder -> {
      builder.subject("Series2")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    }, weekdays, 4);

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Series1")
        .startsAt(LocalDateTime.parse("2025-05-12T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-12T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.FORWARD, EditProperty.SUBJECT,
        targetEvent, "Series2");

    try {
      command.execute(model, view);
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Edit would create event with same subject, start, and end as existing event",
          e.getMessage());
    }
  }

  @Test
  public void testEditSeriesCreatesConflict() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);
    weekdays.add(DayOfWeek.WEDNESDAY);

    model.createEventSeries(builder -> {
      builder.subject("Meeting")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    }, weekdays, 4);

    model.createEvent(builder -> {
      builder.subject("Conflict")
          .startsAt(LocalDateTime.parse("2025-05-05T14:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T15:00"));
    });

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Meeting")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command1 = new EditEventCommand(EditScope.SERIES, EditProperty.SUBJECT,
        targetEvent, "Conflict");
    command1.execute(model, view);

    targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Conflict")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    targetEvent = targetBuilder.build();

    Command command2 = new EditEventCommand(EditScope.SERIES, EditProperty.END,
        targetEvent, "2025-05-05T15:00");
    command2.execute(model, view);

    targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Conflict")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T15:00"));
    targetEvent = targetBuilder.build();

    Command command3 = new EditEventCommand(EditScope.SERIES, EditProperty.START,
        targetEvent, "2025-05-05T14:00");

    try {
      command3.execute(model, view);
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Edit would create event with same subject, start, and end as existing event",
          e.getMessage());
    }
  }

  @Test
  public void testEditSeriesSubjectCreatesConflict() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);
    weekdays.add(DayOfWeek.WEDNESDAY);

    model.createEventSeries(builder -> {
      builder.subject("Series1")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    }, weekdays, 4);

    model.createEventSeries(builder -> {
      builder.subject("Series2")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    }, weekdays, 4);

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Series1")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.SERIES, EditProperty.SUBJECT,
        targetEvent, "Series2");

    try {
      command.execute(model, view);
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Edit would create event with same subject, start, and end as existing event",
          e.getMessage());
    }
  }

  @Test
  public void testEditSeriesStartTimeCreatesConflictWithSingleEvent() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);

    model.createEventSeries(builder -> {
      builder.subject("WeeklySeries")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    }, weekdays, 3);

    model.createEvent(builder -> {
      builder.subject("WeeklySeries")
          .startsAt(LocalDateTime.parse("2025-05-19T14:00"))
          .endsAt(LocalDateTime.parse("2025-05-19T15:00"));
    });

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("WeeklySeries")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command1 = new EditEventCommand(EditScope.SERIES, EditProperty.END,
        targetEvent, "2025-05-05T15:00");
    command1.execute(model, view);

    targetBuilder = new EventV1.Builder();
    targetBuilder.subject("WeeklySeries")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T15:00"));
    targetEvent = targetBuilder.build();

    Command command2 = new EditEventCommand(EditScope.SERIES, EditProperty.START,
        targetEvent, "2025-05-05T14:00");

    try {
      command2.execute(model, view);
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Edit would create event with same subject, start, and end as existing event",
          e.getMessage());
    }
  }

  @Test
  public void testEditSingleEventLocation() {
    model.createEvent(builder -> {
      builder.subject("Meeting")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    });

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Meeting")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.SINGLE, EditProperty.LOCATION,
        targetEvent, "online");
    command.execute(model, view);

    List<Event> events = model.filterEvents(event ->
        event.subject().equals("Meeting"));
    assertEquals(1, events.size());
    assertEquals(Location.ONLINE, events.get(0).location());
  }

  @Test
  public void testEditSingleEventLocationToPhysical() {
    model.createEvent(builder -> {
      builder.subject("Meeting")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"))
          .location(Location.ONLINE);
    });

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Meeting")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.SINGLE, EditProperty.LOCATION,
        targetEvent, "physical");
    command.execute(model, view);

    List<Event> events = model.filterEvents(event ->
        event.subject().equals("Meeting"));
    assertEquals(1, events.size());
    assertEquals(Location.PHYSICAL, events.get(0).location());
  }

  @Test
  public void testEditSingleEventStatus() {
    model.createEvent(builder -> {
      builder.subject("Meeting")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    });

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Meeting")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.SINGLE, EditProperty.STATUS,
        targetEvent, "private");
    command.execute(model, view);

    List<Event> events = model.filterEvents(event ->
        event.subject().equals("Meeting"));
    assertEquals(1, events.size());
    assertEquals(Status.PRIVATE, events.get(0).status());
  }

  @Test
  public void testEditSingleEventStatusToPublic() {
    model.createEvent(builder -> {
      builder.subject("Meeting")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"))
          .status(Status.PRIVATE);
    });

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Meeting")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.SINGLE, EditProperty.STATUS,
        targetEvent, "public");
    command.execute(model, view);

    List<Event> events = model.filterEvents(event ->
        event.subject().equals("Meeting"));
    assertEquals(1, events.size());
    assertEquals(Status.PUBLIC, events.get(0).status());
  }

  @Test
  public void testEditEventsForwardLocation() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);
    weekdays.add(DayOfWeek.WEDNESDAY);

    model.createEventSeries(builder -> {
      builder.subject("Standup")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"))
          .location(Location.PHYSICAL);
    }, weekdays, 6);

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Standup")
        .startsAt(LocalDateTime.parse("2025-05-12T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-12T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.FORWARD, EditProperty.LOCATION,
        targetEvent, "online");
    command.execute(model, view);

    List<Event> physicalEvents = model.filterEvents(event ->
        event.subject().equals("Standup") && event.location() == Location.PHYSICAL);
    List<Event> onlineEvents = model.filterEvents(event ->
        event.subject().equals("Standup") && event.location() == Location.ONLINE);

    assertEquals(2, physicalEvents.size());
    assertEquals(4, onlineEvents.size());
  }

  @Test
  public void testEditSeriesStatus() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);
    weekdays.add(DayOfWeek.WEDNESDAY);

    model.createEventSeries(builder -> {
      builder.subject("TeamMeeting")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"))
          .status(Status.PUBLIC);
    }, weekdays, 6);

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("TeamMeeting")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.SERIES, EditProperty.STATUS,
        targetEvent, "private");
    command.execute(model, view);

    List<Event> events = model.filterEvents(event ->
        event.subject().equals("TeamMeeting") && event.status() == Status.PRIVATE);
    assertEquals(6, events.size());
  }

  @Test
  public void testEditLocationInvalidValue() {
    model.createEvent(builder -> {
      builder.subject("Meeting")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    });

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Meeting")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.SINGLE, EditProperty.LOCATION,
        targetEvent, "invalid");

    try {
      command.execute(model, view);
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Unknown location", e.getMessage());
    }
  }

  @Test
  public void testEditStatusInvalidValue() {
    model.createEvent(builder -> {
      builder.subject("Meeting")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    });

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Meeting")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.SINGLE, EditProperty.STATUS,
        targetEvent, "invalid");

    try {
      command.execute(model, view);
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Unknown status", e.getMessage());
    }
  }

  @Test
  public void testEditSeriesLocationKeepsSameSeriesId() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);

    model.createEventSeries(builder -> {
      builder.subject("Meeting")
          .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
          .endsAt(LocalDateTime.parse("2025-05-05T11:00"))
          .location(Location.PHYSICAL);
    }, weekdays, 3);

    List<Event> eventsBefore = model.filterEvents(event ->
        event.subject().equals("Meeting"));

    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("Meeting")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.SERIES, EditProperty.LOCATION,
        targetEvent, "online");
    command.execute(model, view);

    List<Event> eventsAfter = model.filterEvents(event ->
        event.subject().equals("Meeting"));

    UUID originalSeriesId = eventsBefore.get(0).seriesId();

    assertEquals(3, eventsAfter.size());
    for (Event event : eventsAfter) {
      assertEquals(originalSeriesId, event.seriesId());
      assertEquals(Location.ONLINE, event.location());
    }
  }

  @Test
  public void testParsePropertyLocation() {
    Readable input = new StringReader(
        "event location Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with online\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
  }

  @Test
  public void testParsePropertyStatus() {
    Readable input = new StringReader(
        "event status Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with private\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
  }

  @Test
  public void testEditEventsForwardEventNotFound() {
    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("NonExistent")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.FORWARD, EditProperty.SUBJECT,
        targetEvent, "New");

    try {
      command.execute(model, view);
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Event not found", e.getMessage());
    }
  }

  @Test
  public void testEditSeriesEventNotFound() {
    EventV1.Builder targetBuilder = new EventV1.Builder();
    targetBuilder.subject("NonExistent")
        .startsAt(LocalDateTime.parse("2025-05-05T10:00"))
        .endsAt(LocalDateTime.parse("2025-05-05T11:00"));
    Event targetEvent = targetBuilder.build();

    Command command = new EditEventCommand(EditScope.SERIES, EditProperty.SUBJECT,
        targetEvent, "New");

    try {
      command.execute(model, view);
      fail("Should throw IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Event not found", e.getMessage());
    }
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