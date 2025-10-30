package model.util;

import static org.junit.Assert.assertEquals;

import calendar.model.util.SeriesDatesGenerator;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import org.junit.Test;

public class SeriesDateGeneratorTest {
  private LocalDateTime from;
  private LocalDateTime to;
  private HashSet<DayOfWeek> weekdays;
  private int repetition;

  @Test
  public void testStartingOnSingleWeek() {
    from = LocalDateTime.parse("2025-10-15T10:00");
    to = LocalDateTime.parse("2025-10-15T12:00");
    weekdays = new HashSet<>();
    weekdays.add(DayOfWeek.WEDNESDAY);
    repetition = 3;

    List<List<LocalDateTime>> result = SeriesDatesGenerator.generate(from, to, weekdays, repetition);

    assertEquals(3, result.size());
    for (List<LocalDateTime> list : result) {
      assertEquals(2, list.size());
    }

    assertEquals(LocalDateTime.parse("2025-10-15T10:00"), result.get(0).get(0));
    assertEquals(LocalDateTime.parse("2025-10-22T10:00"), result.get(1).get(0));
    assertEquals(LocalDateTime.parse("2025-10-29T10:00"), result.get(2).get(0));
  }
}
