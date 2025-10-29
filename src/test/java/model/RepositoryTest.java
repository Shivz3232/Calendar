package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import calendar.model.Event;
import calendar.model.IEvent;
import calendar.model.IRepository;
import calendar.model.Repository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import org.junit.Before;
import org.junit.Test;

public class RepositoryTest {
  private IRepository repository;
  private IEvent event1;
  private UUID series1Id;
  private IEvent event2;
  private IEvent event3;
  private IEvent event4;

  @Before
  public void setUp() {
    this.event1 = new Event.Builder().subject("subject")
        .startsAt(LocalDateTime.parse("2018-01-01T00:00"))
        .endsAt(LocalDateTime.parse("2018-01-01T01:00"))
        .build();

    this.series1Id = UUID.randomUUID();
    this.event2 = new Event.Builder().subject("subject2")
        .startsAt(LocalDateTime.parse("2018-01-01T00:00"))
        .endsAt(LocalDateTime.parse("2018-01-01T01:00"))
        .seriesId(this.series1Id)
        .build();

    this.event3 = new Event.Builder().subject("subject")
        .startsAt(LocalDateTime.parse("2018-01-02T00:00"))
        .endsAt(LocalDateTime.parse("2018-01-02T01:00"))
        .seriesId(this.series1Id)
        .build();

    this.event4 = new Event.Builder().subject("subject")
        .startsAt(LocalDateTime.parse("2018-02-01T00:00"))
        .endsAt(LocalDateTime.parse("2018-02-01T01:00"))
        .build();

    this.repository = new Repository();
    repository.insertAll(List.of(event1, event2, event3, event4));
  }


  @Test
  public void testFilterSeries() {
    List<IEvent> results = repository.filter(event -> event.seriesId().equals(this.series1Id));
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
}
