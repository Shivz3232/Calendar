package calendar.util;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;

public class PickReadable {
  public static Readable load(String[] args) {
    if (args.length == 3 && args[1].equals("--mode") && args[2].equals("interactive")) {
      return new InputStreamReader(System.in);
    } else if (args.length == 4 && args[1].equals("--mode") && args[2].equals("headless")) {
      try {
        return newWriter(args[3]);
      }  catch (IOException | IllegalArgumentException e) {
        System.err.println(e.getMessage());
        return null;
      }
    }

    System.out.println("Invalid arguments");
    return null;
  }

  protected static Readable newWriter(String filePath) throws IOException {
    return Files.newBufferedReader(PathObj.getPathObj(filePath));
  }
}
