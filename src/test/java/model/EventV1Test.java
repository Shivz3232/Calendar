package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import calendar.model.Event;
import calendar.model.EventV1;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;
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
          .startsAt(LocalDateTime.parse("2018-01-01T00:00:00"))
          .endsAt(LocalDateTime.parse("2017-02-01T00:00:00"))
          .build();

      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    }
  }

  @Test
  public void testEqualsSelf() {
    Event event = new EventV1.Builder().subject("subject")
        .startsAt(LocalDateTime.parse("2018-01-01T00:00"))
        .endsAt(LocalDateTime.parse("2018-01-01T01:00"))
        .build();

    assert event.equals(event);
  }

  @Test
  public void testEqualsNull() {
    Event event = new EventV1.Builder().subject("subject")
        .startsAt(LocalDateTime.parse("2018-01-01T00:00"))
        .endsAt(LocalDateTime.parse("2018-01-01T01:00"))
        .build();

    assert !event.equals(null);
  }

  @Test
  public void testEqualsWithOtherType() {
    Event event = new EventV1.Builder().subject("subject")
        .startsAt(LocalDateTime.parse("2018-01-01T00:00"))
        .endsAt(LocalDateTime.parse("2018-01-01T01:00"))
        .build();

    assert !event.equals("");
  }

  @Test
  public void returnsTrueWhenAllMatch() {
    LocalDateTime start = LocalDateTime.parse("2018-01-01T00:00");
    LocalDateTime end = LocalDateTime.parse("2018-01-01T01:00");

    Event event = new EventV1.Builder().subject("Meeting")
        .startsAt(start)
        .endsAt(end)
        .build();

    assertTrue(event.matches("Meeting", start, end));
  }

  @Test
  public void returnsFalseWhenSubjectDoesNotMatch() {
    LocalDateTime start = LocalDateTime.parse("2018-01-01T00:00");
    LocalDateTime end = LocalDateTime.parse("2018-01-01T01:00");

    Event event = new EventV1.Builder().subject("Meeting")
        .startsAt(start)
        .endsAt(end)
        .build();

    assertFalse(event.matches("Different", start, end));
  }

  @Test
  public void returnsFalseWhenStartDoesNotMatch() {
    LocalDateTime start = LocalDateTime.parse("2018-01-01T00:00");
    LocalDateTime end = LocalDateTime.parse("2018-01-01T01:00");

    Event event = new EventV1.Builder().subject("Meeting")
        .startsAt(start)
        .endsAt(end)
        .build();

    LocalDateTime differentStart = start.plusHours(1);
    assertFalse(event.matches("Meeting", differentStart, end));
  }

  @Test
  public void returnsFalseWhenEndDoesNotMatch() {
    LocalDateTime start = LocalDateTime.parse("2018-01-01T00:00");
    LocalDateTime end = LocalDateTime.parse("2018-01-01T01:00");

    Event event = new EventV1.Builder().subject("Meeting")
        .startsAt(start)
        .endsAt(end)
        .build();

    LocalDateTime differentEnd = end.plusHours(1);
    assertFalse(event.matches("Meeting", start, differentEnd));
  }

  @Test
  public void testCopyEvent() {
    Event event = new EventV1.Builder().subject("subject")
        .description("description")
        .startsAt(LocalDateTime.parse("2018-01-01T00:00"))
        .endsAt(LocalDateTime.parse("2018-01-01T01:00"))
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
    LocalDateTime date = LocalDateTime.parse("2018-01-01T00:00");

    Event event = new EventV1.Builder().subject("subject")
        .description("description")
        .startsAt(date)
        .endsAt(LocalDateTime.parse("2018-01-01T01:00"))
        .build();

    assertEquals(event.hashCode(), Objects.hash(date.toLocalDate()
                                          .atStartOfDay(ZoneId.systemDefault())));
  }
}
