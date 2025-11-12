package model;

import static org.junit.Assert.assertEquals;

import calendar.model.Calendars;
import calendar.model.Event;
import calendar.model.EventBuilder;
import calendar.model.EventV1;
import java.time.LocalDateTime;
import java.util.List;
import java.util.TimeZone;
import org.junit.Before;
import org.junit.Test;

/**
 * A Junit test class to test the Calendars class.
 */
public class CalendarsTest {
  private Calendars calendars;
  private Event event;

  /**
   * Sets up an instance of Calendars class along with a dummy event.
   */
  @Before
  public void setUp() {
    calendars = new Calendars();
    EventBuilder builder = new EventV1.Builder().subject("test")
        .startsAt(LocalDateTime.parse("2025-11-11T00:00").atZone(TimeZone.getDefault().toZoneId()))
        .endsAt(LocalDateTime.parse("2025-11-11T01:00").atZone(TimeZone.getDefault().toZoneId()));

    event = builder.build();
  }

  @Test
  public void testCreatingCalendarWithAnExistingName() {
    try {
      calendars.createCalendar("A", TimeZone.getTimeZone("America/Los_Angeles"));
      calendars.createCalendar("A", TimeZone.getTimeZone("America/Los_Angeles"));
      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    }

    calendars.setActiveCalendar("A");
    assertEquals("A", calendars.activeCalendarName());
  }

  @Test
  public void testSettingNonExistingCalendar() {
    try {
      calendars.setActiveCalendar("test");
      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    }
  }

  @Test
  public void testGetActiveCalendarWithoutSetting() {
    try {
      calendars.activeCalendar();
      assert false;
    } catch (IllegalStateException e) {
      assert true;
    }
  }

  @Test
  public void testGetNonExistingCalendar() {
    try {
      calendars.getCalendar("test");
      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    }
  }

  @Test
  public void testExistsWithoutActiveCalendar() {
    try {
      calendars.exists(event);
      assert false;
    } catch (IllegalStateException e) {
      assert true;
    }
  }

  @Test
  public void testInsertWithoutActiveCalendar() {
    try {
      calendars.insert(event);
      assert false;
    } catch (IllegalStateException e) {
      assert true;
    }
  }

  @Test
  public void testInsertAllWithoutActiveCalendar() {
    try {
      calendars.insertAll(List.of(event));
      assert false;
    } catch (IllegalStateException e) {
      assert true;
    }
  }

  @Test
  public void testDeleteWithoutActiveCalendar() {
    try {
      calendars.delete(event);
      assert false;
    }  catch (IllegalStateException e) {
      assert true;
    }
  }

  @Test
  public void testIteratorWithoutActiveCalendar() {
    try {
      calendars.iterator();
      assert false;
    }  catch (IllegalStateException e) {
      assert true;
    }
  }

  @Test
  public void testFilterWithoutActiveCalendar() {
    try {
      calendars.filter(null);
      assert false;
    }  catch (IllegalStateException e) {
      assert true;
    }
  }
}
