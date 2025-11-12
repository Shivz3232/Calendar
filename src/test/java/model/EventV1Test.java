package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import calendar.model.Event;
import calendar.model.EventV1;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.TimeZone;
import java.util.UUID;
import org.junit.Test;

/**
 * Test class to test EventV1.
 */
public class EventV1Test {
  @Test
  public void testEndsAtBeforeStartsAt() {
    try {
      new EventV1.Builder().subject("subject")
          .startsAt(
              LocalDateTime.parse("2018-01-01T00:00:00").atZone(TimeZone.getDefault().toZoneId()))
          .endsAt(
              LocalDateTime.parse("2017-02-01T00:00:00").atZone(TimeZone.getDefault().toZoneId()))
          .build();

      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    }
  }

  @Test
  public void testEqualsSelf() {
    Event event = new EventV1.Builder().subject("subject")
        .startsAt(LocalDateTime.parse("2018-01-01T00:00").atZone(TimeZone.getDefault().toZoneId()))
        .endsAt(LocalDateTime.parse("2018-01-01T01:00").atZone(TimeZone.getDefault().toZoneId()))
        .build();

    assert event.equals(event);
  }

  @Test
  public void testEqualsNull() {
    Event event = new EventV1.Builder().subject("subject")
        .startsAt(LocalDateTime.parse("2018-01-01T00:00").atZone(TimeZone.getDefault().toZoneId()))
        .endsAt(LocalDateTime.parse("2018-01-01T01:00").atZone(TimeZone.getDefault().toZoneId()))
        .build();

    assert !event.equals(null);
  }

  @Test
  public void testEqualsWithOtherType() {
    Event event = new EventV1.Builder().subject("subject")
        .startsAt(LocalDateTime.parse("2018-01-01T00:00").atZone(TimeZone.getDefault().toZoneId()))
        .endsAt(LocalDateTime.parse("2018-01-01T01:00").atZone(TimeZone.getDefault().toZoneId()))
        .build();

    assert !event.equals("");
  }

  @Test
  public void returnsTrueWhenAllMatch() {
    ZonedDateTime start =
        LocalDateTime.parse("2018-01-01T00:00").atZone(TimeZone.getDefault().toZoneId());
    ZonedDateTime end =
        LocalDateTime.parse("2018-01-01T01:00").atZone(TimeZone.getDefault().toZoneId());

    Event event = new EventV1.Builder().subject("Meeting")
        .startsAt(start)
        .endsAt(end)
        .build();

    assertTrue(event.matches("Meeting", start, end));
  }

  @Test
  public void returnsFalseWhenSubjectDoesNotMatch() {
    ZonedDateTime start =
        LocalDateTime.parse("2018-01-01T00:00").atZone(TimeZone.getDefault().toZoneId());
    ZonedDateTime end =
        LocalDateTime.parse("2018-01-01T01:00").atZone(TimeZone.getDefault().toZoneId());

    Event event = new EventV1.Builder().subject("Meeting")
        .startsAt(start)
        .endsAt(end)
        .build();

    assertFalse(event.matches("Different", start, end));
  }

  @Test
  public void returnsFalseWhenStartDoesNotMatch() {
    ZonedDateTime start =
        LocalDateTime.parse("2018-01-01T00:00").atZone(TimeZone.getDefault().toZoneId());
    ZonedDateTime end =
        LocalDateTime.parse("2018-01-01T01:00").atZone(TimeZone.getDefault().toZoneId());

    Event event = new EventV1.Builder().subject("Meeting")
        .startsAt(start)
        .endsAt(end)
        .build();

    ZonedDateTime differentStart = start.plusHours(1);
    assertFalse(event.matches("Meeting", differentStart, end));
  }

  @Test
  public void returnsFalseWhenEndDoesNotMatch() {
    ZonedDateTime start =
        LocalDateTime.parse("2018-01-01T00:00").atZone(TimeZone.getDefault().toZoneId());
    ZonedDateTime end =
        LocalDateTime.parse("2018-01-01T01:00").atZone(TimeZone.getDefault().toZoneId());

    Event event = new EventV1.Builder().subject("Meeting")
        .startsAt(start)
        .endsAt(end)
        .build();

    ZonedDateTime differentEnd = end.plusHours(1);
    assertFalse(event.matches("Meeting", start, differentEnd));
  }

  @Test
  public void testCopyEvent() {
    Event event = new EventV1.Builder().subject("subject")
        .description("description")
        .startsAt(LocalDateTime.parse("2018-01-01T00:00").atZone(TimeZone.getDefault().toZoneId()))
        .endsAt(LocalDateTime.parse("2018-01-01T01:00").atZone(TimeZone.getDefault().toZoneId()))
        .build();

    EventV1.Builder builder = new EventV1.Builder(event);

    builder.subject("subject2");
    builder.description("description2");
    UUID seriesId = UUID.randomUUID();
    builder.seriesId(seriesId);

    Event copy = builder.build();

    assertNotEquals(copy, event);
    assertEquals("subject2", copy.subject());
    assertEquals("description2", copy.description());
    assertEquals(seriesId, copy.seriesId());
  }

  @Test
  public void testHashCode() {
    ZonedDateTime date =
        LocalDateTime.parse("2018-01-01T00:00").atZone(TimeZone.getDefault().toZoneId());

    Event event = new EventV1.Builder().subject("subject")
        .description("description")
        .startsAt(date)
        .endsAt(LocalDateTime.parse("2018-01-01T01:00").atZone(TimeZone.getDefault().toZoneId()))
        .build();

    assertEquals(event.hashCode(), Objects.hash(date.toLocalDate()
        .atStartOfDay(ZoneId.systemDefault())));
  }
}
