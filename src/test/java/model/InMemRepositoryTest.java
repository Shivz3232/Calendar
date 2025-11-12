package model;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import calendar.model.Event;
import calendar.model.EventV1;
import calendar.model.InMemRepository;
import calendar.model.Repository;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.TimeZone;
import java.util.UUID;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class to test InMemRepository.
 */
public class InMemRepositoryTest {
  private Repository repository;
  private Event event1;
  private UUID series1Id;
  private Event event2;
  private Event event3;
  private Event event4;

  /**
   * Initializes these fields before every test.
   */
  @Before
  public void setUp() {
    this.event1 = new EventV1.Builder().subject("subject")
        .startsAt(LocalDateTime.parse("2018-01-01T00:00").atZone(TimeZone.getDefault().toZoneId()))
        .endsAt(LocalDateTime.parse("2018-01-01T01:00").atZone(TimeZone.getDefault().toZoneId()))
        .build();

    this.series1Id = UUID.randomUUID();
    this.event2 = new EventV1.Builder().subject("subject2")
        .startsAt(LocalDateTime.parse("2018-01-01T00:00").atZone(TimeZone.getDefault().toZoneId()))
        .endsAt(LocalDateTime.parse("2018-01-01T01:00").atZone(TimeZone.getDefault().toZoneId()))
        .seriesId(this.series1Id)
        .build();

    this.event3 = new EventV1.Builder().subject("subject")
        .startsAt(LocalDateTime.parse("2018-01-02T00:00").atZone(TimeZone.getDefault().toZoneId()))
        .endsAt(LocalDateTime.parse("2018-01-02T01:00").atZone(TimeZone.getDefault().toZoneId()))
        .seriesId(this.series1Id)
        .build();

    this.event4 = new EventV1.Builder().subject("subject")
        .startsAt(LocalDateTime.parse("2018-02-01T00:00").atZone(TimeZone.getDefault().toZoneId()))
        .endsAt(LocalDateTime.parse("2018-02-01T01:00").atZone(TimeZone.getDefault().toZoneId()))
        .build();

    this.repository = new InMemRepository();
    repository.insertAll(List.of(event1, event2, event3, event4));
  }


  @Test
  public void testFilterSeries() {
    List<Event> results = repository.filter(event -> event.seriesId().equals(this.series1Id));
    assertFalse(results.contains(event1));
    assertTrue(results.contains(this.event2));
    assertTrue(results.contains(this.event3));
    assertFalse(results.contains(this.event4));
  }

  @Test
  public void testDeleteEvent() {
    repository.delete(event1);
    assertFalse(repository.exists(event1));
    assertTrue(repository.exists(this.event2));
    assertTrue(repository.exists(this.event3));
    assertTrue(repository.exists(this.event4));
  }

  @Test
  public void testDeleteNonExistingEvent() {
    repository.delete(event1);
    try {
      repository.delete(event1);
      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    } catch (Exception e) {
      assert false;
    }
  }

  @Test
  public void testIterator() {
    repository.insert(event1);

    assertNotNull(repository.iterator());
  }
}
