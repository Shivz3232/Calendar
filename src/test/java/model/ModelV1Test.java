package model;

import static org.junit.Assert.assertEquals;

import calendar.controller.commands.CsvExportCommand;
import calendar.model.Event;
import calendar.model.Location;
import calendar.model.ModelV1;
import calendar.model.Status;
import java.io.BufferedWriter;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.TimeZone;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class to test ModelV1.
 */
public class ModelV1Test {
  private ModelV1 model;

  /**
   * Initializes these fields before every test.
   */
  @Before
  public void setUp() {
    model = new ModelV1();
    model.createCalendar("test", TimeZone.getTimeZone("UTC"));
    model.useCalendar("test");
  }

  @Test
  public void testCreateDuplicateEvent() {
    model.createEvent(builder -> {
      builder.subject("subject")
          .startsAt(
              LocalDateTime.parse("2025-01-01T00:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2025-01-02T00:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    try {
      model.createEvent(builder -> {
        builder.subject("subject")
            .startsAt(LocalDateTime.parse("2025-01-01T00:00")
                .atZone(TimeZone.getDefault().toZoneId()))
            .endsAt(
                LocalDateTime.parse("2025-01-02T00:00")
                    .atZone(TimeZone.getDefault().toZoneId()));
      });

      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    }
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateEventSeriesWithNullWeekdays() {
    model.createEventSeries(builder -> {
      builder.subject("subject")
          .startsAt(LocalDateTime.parse("2025-01-01T00:00")
              .atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2025-01-02T00:00")
              .atZone(TimeZone.getDefault().toZoneId()));
    }, null, 0);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateEventSeriesWithEmptyWeekdays() {
    model.createEventSeries(builder -> {
      builder.subject("subject")
          .startsAt(ZonedDateTime.parse("2025-01-01T00:00"))
          .endsAt(ZonedDateTime.parse("2025-01-02T00:00"));
    }, new HashSet<DayOfWeek>(), 0);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateEventSeriesRepeatUntilWithNullWeekdays() {
    model.createEventSeries(builder -> {
      builder.subject("subject")
          .startsAt(ZonedDateTime.parse("2025-01-01T00:00"))
          .endsAt(ZonedDateTime.parse("2025-01-02T00:00"));
    }, null, LocalDate.parse("2025-02-01"));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateEventSeriesRepeatUntilWithEmptyWeekdays() {
    model.createEventSeries(builder -> {
      builder.subject("subject")
          .startsAt(ZonedDateTime.parse("2025-01-01T00:00"))
          .endsAt(ZonedDateTime.parse("2025-01-02T00:00"));
    }, new HashSet<DayOfWeek>(), LocalDate.parse("2025-02-01"));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateEventSeriesWithNullRepeatUntil() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);

    model.createEventSeries(builder -> {
      builder.subject("subject")
          .startsAt(ZonedDateTime.parse("2025-01-01T00:00"))
          .endsAt(ZonedDateTime.parse("2025-01-02T00:00"));
    }, weekdays, null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateEventSeriesWithInvalidRepeatUntil() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);

    model.createEventSeries(builder -> {
      builder.subject("subject")
          .startsAt(LocalDateTime.parse("2025-01-01T00:00")
              .atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2025-01-02T00:00")
              .atZone(TimeZone.getDefault().toZoneId()));
    }, weekdays, LocalDate.parse("2024-02-01"));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateEventSeriesWithRepeatUntilBeforeEndsAt() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);

    model.createEventSeries(builder -> {
      builder.subject("subject")
          .startsAt(LocalDateTime.parse("2025-01-01T00:00")
              .atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2025-01-01T05:00")
              .atZone(TimeZone.getDefault().toZoneId()));
    }, weekdays, LocalDate.parse("2024-02-01"));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateEventSeriesThatClashesWithExistingEvent() {
    model.createEvent(builder -> {
      builder.subject("subject")
          .startsAt(LocalDateTime.parse("2025-10-01T00:00")
              .atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2025-10-01T05:00")
              .atZone(TimeZone.getDefault().toZoneId()));
    });

    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.WEDNESDAY);

    model.createEventSeries(builder -> {
      builder.subject("subject")
          .startsAt(LocalDateTime.parse("2025-10-01T00:00")
              .atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2025-10-01T05:00")
              .atZone(TimeZone.getDefault().toZoneId()));
    }, weekdays, 1);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateEventSeriesWithInvalidEvent() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);

    model.createEventSeries(builder -> {
      builder.subject("subject")
          .startsAt(LocalDateTime.parse("2025-01-01T00:00")
              .atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2024-01-02T00:00")
              .atZone(TimeZone.getDefault().toZoneId()));
    }, weekdays, 1);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateEventSeriesWithInvalidEvent2() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);

    model.createEventSeries(builder -> {
      builder.subject("subject")
          .startsAt(LocalDateTime.parse("2025-01-01T00:00")
              .atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2024-01-02T00:00")
              .atZone(TimeZone.getDefault().toZoneId()));
    }, weekdays, LocalDate.parse("2025-01-20"));
  }

  @Test
  public void testAllEvents() {
    model.createEvent(builder -> {
      builder.subject("subject")
          .startsAt(LocalDateTime.parse("2025-01-01T00:00")
              .atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2025-01-02T00:00")
              .atZone(TimeZone.getDefault().toZoneId()));
    });

    List<Event> events = new ArrayList<>();

    for (Event event : model.allEvents()) {
      events.add(event);
    }

    assertEquals(1, events.size());
  }

  @Test
  public void testExportedOutput() {
    class MockModelV1 extends ModelV1 {
      public String content;

      @Override
      protected void writeToFile(String filePath, String content) {
        this.content = content;
      }
    }

    MockModelV1 model = new MockModelV1();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");
    model.createEvent(builder -> {
      builder.subject(",").startsAt(
              LocalDateTime.parse("2025-10-01T08:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2025-10-01T17:00").atZone(TimeZone.getDefault().toZoneId()));
    });
    model.createEvent(builder -> {
      builder.subject("A").startsAt(
              LocalDateTime.parse("2025-10-01T08:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2025-10-01T17:00").atZone(TimeZone.getDefault().toZoneId()));
    });
    model.createEvent(builder -> {
      builder.subject("\"").startsAt(
              LocalDateTime.parse("2025-10-01T08:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2025-10-01T17:00").atZone(TimeZone.getDefault().toZoneId()));
    });
    model.createEvent(builder -> {
      builder.subject("\n").startsAt(
              LocalDateTime.parse("2025-10-01T08:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2025-10-01T17:00").atZone(TimeZone.getDefault().toZoneId()));
    });

    model.exportToCsv("tmp/test.csv");

    assertEquals(
        "Subject,Description,Start Date,Start Time,End Date,End Time"
            + System.lineSeparator()
            + "\",\",,01/10/2025,08:00 AM,01/10/2025,05:00 PM"
            + System.lineSeparator()
            + "A,,01/10/2025,08:00 AM,01/10/2025,05:00 PM"
            + System.lineSeparator()
            + "\"\"\"\",,01/10/2025,08:00 AM,01/10/2025,05:00 PM"
            + System.lineSeparator()
            + "\"\n\",,01/10/2025,08:00 AM,01/10/2025,05:00 PM"
            + System.lineSeparator(),
        model.content);
  }

  @Test
  public void testExportedOutput2() {
    class MockModelV1 extends ModelV1 {
      public String content;

      @Override
      protected void writeToFile(String filePath, String content) {
        this.content = content;
      }
    }

    MockModelV1 model = new MockModelV1();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");
    model.createEvent(builder -> {
      builder.subject("A").startsAt(
              LocalDateTime.parse("2025-10-01T08:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(LocalDateTime.parse("2025-10-01T17:00").atZone(TimeZone.getDefault().toZoneId()))
          .location(Location.ONLINE)
          .status(Status.PRIVATE)
          .description("Hello World!");
    });

    model.exportToCsv("tmp/test.csv");

    assertEquals(
        "Subject,Description,Start Date,Start Time,End Date,End Time"
            + System.lineSeparator()
            + "A,Hello World!,01/10/2025,08:00 AM,01/10/2025,05:00 PM"
            + System.lineSeparator(),
        model.content);
  }
}
