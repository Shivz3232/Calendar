package view;

import calendar.view.AppendableView;
import calendar.view.View;
import java.io.IOException;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class to test AppendableView.
 */
public class AppendableViewTest {
  private View view;

  @Test
  public void testNullAppendable() {
    try {
      new AppendableView(null);
      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    } catch (Exception e) {
      assert false;
    }
  }

  @Test
  public void testIoExceptionAppendable() {
    class TestAppendable implements Appendable {
      @Override
      public Appendable append(CharSequence csq) throws IOException {
        throw new IOException();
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

    view = new AppendableView(new TestAppendable());
    try {
      view.render("Hello World");
      assert false;
    } catch (IllegalStateException e) {
      assert true;
    } catch (Exception e) {
      assert false;
    }
  }
}
