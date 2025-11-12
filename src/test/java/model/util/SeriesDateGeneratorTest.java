package model.util;

import static org.junit.Assert.assertEquals;

import calendar.model.util.SeriesDatesGenerator;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.TimeZone;
import org.junit.Test;

/**
 * Test class to test SeriesDateGenerator.
 */
public class SeriesDateGeneratorTest {
  private ZonedDateTime from;
  private ZonedDateTime to;
  private HashSet<DayOfWeek> weekdays;
  private int repetition;
  private LocalDate repeatUntil;

  @Test
  public void testStartingOnSingleWeek() {
    from = LocalDateTime.parse("2025-10-15T10:00").atZone(TimeZone.getDefault().toZoneId());
    to = LocalDateTime.parse("2025-10-15T12:00").atZone(TimeZone.getDefault().toZoneId());
    weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.WEDNESDAY);
    repetition = 3;

    List<List<ZonedDateTime>> result =
        SeriesDatesGenerator.generate(from, to, weekdays, repetition);

    assertEquals(3, result.size());
    for (List<ZonedDateTime> list : result) {
      assertEquals(2, list.size());
    }

    assertEquals(LocalDateTime.parse("2025-10-15T10:00").atZone(TimeZone.getDefault().toZoneId()),
        result.get(0).get(0));
    assertEquals(LocalDateTime.parse("2025-10-22T10:00").atZone(TimeZone.getDefault().toZoneId()),
        result.get(1).get(0));
    assertEquals(LocalDateTime.parse("2025-10-29T10:00").atZone(TimeZone.getDefault().toZoneId()),
        result.get(2).get(0));
  }

  @Test
  public void testStartingOnSingleWeekRepeatUntil() {
    from = LocalDateTime.parse("2025-10-15T10:00").atZone(TimeZone.getDefault().toZoneId());
    to = LocalDateTime.parse("2025-10-15T12:00").atZone(TimeZone.getDefault().toZoneId());
    weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.WEDNESDAY);
    repeatUntil = LocalDate.parse("2025-10-30");

    List<List<ZonedDateTime>> result =
        SeriesDatesGenerator.generate(from, to, weekdays, repeatUntil);

    assertEquals(3, result.size());
    for (List<ZonedDateTime> list : result) {
      assertEquals(2, list.size());
    }

    assertEquals(LocalDateTime.parse("2025-10-15T10:00").atZone(TimeZone.getDefault().toZoneId()),
        result.get(0).get(0));
    assertEquals(LocalDateTime.parse("2025-10-22T10:00").atZone(TimeZone.getDefault().toZoneId()),
        result.get(1).get(0));
    assertEquals(LocalDateTime.parse("2025-10-29T10:00").atZone(TimeZone.getDefault().toZoneId()),
        result.get(2).get(0));
  }

  @Test
  public void testStartingWeekDayGreaterThanSelectedWeekdays() {
    from = LocalDateTime.parse("2025-10-15T10:00").atZone(TimeZone.getDefault().toZoneId());
    to = LocalDateTime.parse("2025-10-15T12:00").atZone(TimeZone.getDefault().toZoneId());
    weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.TUESDAY);
    repetition = 1;

    List<List<ZonedDateTime>> result =
        SeriesDatesGenerator.generate(from, to, weekdays, repetition);

    assertEquals(LocalDateTime.parse("2025-10-21T10:00").atZone(TimeZone.getDefault().toZoneId()),
        result.get(0).get(0));
  }

  @Test
  public void testStartingWeekDayGreaterThanSelectedWeekdaysRepeatUntil() {
    from = LocalDateTime.parse("2025-10-15T10:00").atZone(TimeZone.getDefault().toZoneId());
    to = LocalDateTime.parse("2025-10-15T12:00").atZone(TimeZone.getDefault().toZoneId());
    weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.TUESDAY);
    repeatUntil = LocalDate.parse("2025-10-22");

    List<List<ZonedDateTime>> result =
        SeriesDatesGenerator.generate(from, to, weekdays, repeatUntil);

    assertEquals(LocalDateTime.parse("2025-10-21T10:00").atZone(TimeZone.getDefault().toZoneId()),
        result.get(0).get(0));
  }

  @Test
  public void testMutation1() {
    from = LocalDateTime.parse("2025-10-15T10:00").atZone(TimeZone.getDefault().toZoneId());
    to = LocalDateTime.parse("2025-10-15T12:00").atZone(TimeZone.getDefault().toZoneId());
    weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.TUESDAY);
    weekdays.add(DayOfWeek.THURSDAY);
    repetition = 1;

    List<List<ZonedDateTime>> result =
        SeriesDatesGenerator.generate(from, to, weekdays, repetition);

    assertEquals(LocalDateTime.parse("2025-10-16T10:00").atZone(TimeZone.getDefault().toZoneId()),
        result.get(0).get(0));
  }

  @Test
  public void testZeroRepetition() {
    from = LocalDateTime.parse("2025-10-15T10:00").atZone(TimeZone.getDefault().toZoneId());
    to = LocalDateTime.parse("2025-10-15T12:00").atZone(TimeZone.getDefault().toZoneId());
    weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.TUESDAY);
    repetition = 0;

    try {
      SeriesDatesGenerator.generate(from, to, weekdays, repetition);
      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    } catch (Exception e) {
      assert false;
    }
  }

  @Test
  public void testNegativeRepetition() {
    from = LocalDateTime.parse("2025-10-15T10:00").atZone(TimeZone.getDefault().toZoneId());
    to = LocalDateTime.parse("2025-10-15T12:00").atZone(TimeZone.getDefault().toZoneId());
    weekdays = new HashSet<>();
    repetition = -1;

    try {
      SeriesDatesGenerator.generate(from, to, weekdays, repetition);
      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    } catch (Exception e) {
      assert false;
    }
  }

  @Test
  public void testEmptyWeekdaysRepeatUntil() {
    from = LocalDateTime.parse("2025-10-15T10:00").atZone(TimeZone.getDefault().toZoneId());
    to = LocalDateTime.parse("2025-10-15T12:00").atZone(TimeZone.getDefault().toZoneId());
    weekdays = new HashSet<>();
    repeatUntil = LocalDate.parse("2025-10-23");

    try {
      SeriesDatesGenerator.generate(from, to, weekdays, repeatUntil);
      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    } catch (Exception e) {
      assert false;
    }
  }

  @Test
  public void testRepeatUntilBeforeEndsAt() {
    from = LocalDateTime.parse("2025-10-15T10:00").atZone(TimeZone.getDefault().toZoneId());
    to = LocalDateTime.parse("2025-10-15T12:00").atZone(TimeZone.getDefault().toZoneId());
    weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.TUESDAY);
    repeatUntil = LocalDate.parse("2025-10-02");

    try {
      SeriesDatesGenerator.generate(from, to, weekdays, repeatUntil);
      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    } catch (Exception e) {
      assert false;
    }
  }
}
