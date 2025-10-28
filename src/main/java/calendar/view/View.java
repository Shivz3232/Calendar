package calendar.view;

import java.io.IOException;

public class View implements IView {
  private final Appendable out;

  public View(Appendable out) {
    if (out == null) {
      throw new IllegalArgumentException("Appendable is null");
    }

    this.out = out;
  }

  @Override
  public void render(String message) {
    try {
      out.append(message);
    } catch (IOException e) {
      throw new IllegalStateException(e.getMessage());
    }
  }
}
