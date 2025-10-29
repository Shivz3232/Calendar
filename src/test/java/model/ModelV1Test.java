package model;

import calendar.model.ModelV1;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import org.junit.Before;
import org.junit.Test;

public class ModelV1Test {
  private ModelV1 model;

  @Before
  public void setUp() {
    model = new ModelV1();
  }

  @Test
  public void testCreateDuplicateEvent() {
    model.createEvent(builder -> {
      builder.subject("subject")
          .startsAt(LocalDateTime.parse("2025-01-01T00:00"))
          .endsAt(LocalDateTime.parse("2025-01-02T00:00"));
    });

    try {
      model.createEvent(builder -> {
        builder.subject("subject")
            .startsAt(LocalDateTime.parse("2025-01-01T00:00"))
            .endsAt(LocalDateTime.parse("2025-01-02T00:00"));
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
          .startsAt(LocalDateTime.parse("2025-01-01T00:00"))
          .endsAt(LocalDateTime.parse("2025-01-02T00:00"));
    }, null, 0);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateEventSeriesWithEmptyWeekdays() {
    model.createEventSeries(builder -> {
      builder.subject("subject")
          .startsAt(LocalDateTime.parse("2025-01-01T00:00"))
          .endsAt(LocalDateTime.parse("2025-01-02T00:00"));
    }, new HashSet<DayOfWeek>(), 0);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateEventSeriesWithInvalidRepetition() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);

    model.createEventSeries(builder -> {
      builder.subject("subject")
          .startsAt(LocalDateTime.parse("2025-01-01T00:00"))
          .endsAt(LocalDateTime.parse("2025-01-02T00:00"));
    }, weekdays, -1);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateEventSeriesRepeatUntilWithNullWeekdays() {
    model.createEventSeries(builder -> {
      builder.subject("subject")
          .startsAt(LocalDateTime.parse("2025-01-01T00:00"))
          .endsAt(LocalDateTime.parse("2025-01-02T00:00"));
    }, null, LocalDate.parse("2025-02-01"));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateEventSeriesRepeatUntilWithEmptyWeekdays() {
    model.createEventSeries(builder -> {
      builder.subject("subject")
          .startsAt(LocalDateTime.parse("2025-01-01T00:00"))
          .endsAt(LocalDateTime.parse("2025-01-02T00:00"));
    }, new HashSet<DayOfWeek>(), LocalDate.parse("2025-02-01"));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateEventSeriesWithNullRepeatUntil() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);

    model.createEventSeries(builder -> {
      builder.subject("subject")
          .startsAt(LocalDateTime.parse("2025-01-01T00:00"))
          .endsAt(LocalDateTime.parse("2025-01-02T00:00"));
    }, weekdays, null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateEventSeriesWithInvalidRepeatUntil() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);

    model.createEventSeries(builder -> {
      builder.subject("subject")
          .startsAt(LocalDateTime.parse("2025-01-01T00:00"))
          .endsAt(LocalDateTime.parse("2025-01-02T00:00"));
    }, weekdays, LocalDate.parse("2024-02-01"));
  }

  @Test(expected = IllegalArgumentException.class)
  public  void testCreateEventSeriesWithRepeatUntilBeforeEndsAt() {
    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.MONDAY);

    model.createEventSeries(builder -> {
      builder.subject("subject")
          .startsAt(LocalDateTime.parse("2025-01-01T00:00"))
          .endsAt(LocalDateTime.parse("2025-01-01T05:00"));
    }, weekdays, LocalDate.parse("2024-02-01"));
  }

  @Test(expected = IllegalArgumentException.class)
  public void testCreateEventSeriesThatClashesWithExistingEvent() {
    model.createEvent(builder -> {
      builder.subject("subject")
          .startsAt(LocalDateTime.parse("2025-10-01T00:00"))
          .endsAt(LocalDateTime.parse("2025-10-01T05:00"));
    });

    HashSet<DayOfWeek> weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.WEDNESDAY);

    model.createEventSeries(builder -> {
      builder.subject("subject")
          .startsAt(LocalDateTime.parse("2025-10-01T00:00"))
          .endsAt(LocalDateTime.parse("2025-10-01T05:00"));
    }, weekdays, 1);
  }
}
