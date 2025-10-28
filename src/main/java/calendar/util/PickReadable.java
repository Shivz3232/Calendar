package calendar.util;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class PickReadable {
  public static Readable load(String[] args) {
    if (args.length == 3 && args[1].equals("--mode") && args[2].equals("interactive")) {
      return new InputStreamReader(System.in);
    } else if (args.length == 4 && args[1].equals("--mode") && args[2].equals("headless")) {
      Path path = Paths.get(args[3]);
      try {
        return Files.newBufferedReader(path);
      }  catch (IOException e) {
        System.err.println(e.getMessage());
        return null;
      }
    }

    System.out.println("Invalid arguments");
    return null;
  }
}
