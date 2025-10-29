package controller.commands;

import static org.junit.Assert.assertEquals;

import calendar.controller.ICommand;
import calendar.controller.commands.PrintCommand;
import calendar.model.IModel;
import calendar.model.Model;
import calendar.view.IView;
import calendar.view.View;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class PrintCommandTest {
  private IModel model;
  private IView view;
  private TestAppendable output;

  @Before
  public void setUp() {
    model = new Model();

    model.createEvent(builder -> {
      builder.subject("subject1")
          .startsAt(LocalDateTime.parse("2018-02-01T01:00"))
          .endsAt(LocalDateTime.parse("2018-02-01T05:00"));
    });

    model.createEvent(builder -> {
      builder.subject("subject4")
          .startsAt(LocalDateTime.parse("2018-02-01T01:00"))
          .endsAt(LocalDateTime.parse("2018-02-01T05:00"));
    });

    model.createEvent(builder -> {
      builder.subject("subject2")
          .startsAt(LocalDateTime.parse("2018-02-01T01:00"))
          .endsAt(LocalDateTime.parse("2018-02-01T06:00"));
    });

    model.createEvent(builder -> {
      builder.subject("subject3")
          .startsAt(LocalDateTime.parse("2018-02-01T01:00"))
          .endsAt(LocalDateTime.parse("2018-02-01T04:00"));
    });

    output = new TestAppendable();
    view = new View(output);
  }

  @Test
  public void testPrintingSameTimeEvents() {
    ICommand command = new PrintCommand(
        LocalDateTime.parse("2018-02-01T00:00"),
        LocalDateTime.parse("2018-02-02T00:00")
    );

    command.execute(model, view);

    List<String> items = output.getItems();

    assertEquals(4, items.size());
    assertEquals("subject3 - 2018-02-01T01:00 - 2018-02-01T04:00\n", items.get(0));
    assertEquals("subject1 - 2018-02-01T01:00 - 2018-02-01T05:00\n", items.get(1));
    assertEquals("subject4 - 2018-02-01T01:00 - 2018-02-01T05:00\n", items.get(2));
    assertEquals("subject2 - 2018-02-01T01:00 - 2018-02-01T06:00\n", items.get(3));
  }

  @Test
  public void testTailOverlap() {
    ICommand command = new PrintCommand(
        LocalDateTime.parse("2018-02-01T05:00"),
        LocalDateTime.parse("2018-02-01T06:00")
    );

    command.execute(model, view);

    List<String> items = output.getItems();

    assertEquals(3, items.size());
    assertEquals("subject1 - 2018-02-01T01:00 - 2018-02-01T05:00\n", items.get(0));
    assertEquals("subject4 - 2018-02-01T01:00 - 2018-02-01T05:00\n", items.get(1));
    assertEquals("subject2 - 2018-02-01T01:00 - 2018-02-01T06:00\n", items.get(2));
  }

  @Test
  public void testHeadOverlap() {
    model = new Model();

    model.createEvent(builder -> {
      builder.subject("subject1")
          .startsAt(LocalDateTime.parse("2018-01-01T11:00"))
          .endsAt(LocalDateTime.parse("2018-01-01T13:00"));
    });

    model.createEvent(builder -> {
      builder.subject("subject2")
          .startsAt(LocalDateTime.parse("2018-01-01T12:00"))
          .endsAt(LocalDateTime.parse("2018-01-01T14:00"));
    });

    model.createEvent(builder -> {
      builder.subject("subject2")
          .startsAt(LocalDateTime.parse("2018-01-01T13:00"))
          .endsAt(LocalDateTime.parse("2018-01-01T14:00"));
    });

    ICommand command = new PrintCommand(
        LocalDateTime.parse("2018-01-01T10:00"),
        LocalDateTime.parse("2018-01-01T12:00")
    );

    command.execute(model, view);

    List<String> items = output.getItems();

    assertEquals(2, items.size());
    assertEquals("subject1 - 2018-01-01T11:00 - 2018-01-01T13:00\n", items.get(0));
    assertEquals("subject2 - 2018-01-01T12:00 - 2018-01-01T14:00\n", items.get(1));
  }

  static class TestAppendable implements Appendable {
    private ArrayList<String> items;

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
