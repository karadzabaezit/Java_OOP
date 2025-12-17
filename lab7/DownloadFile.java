import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

public class DownloadFile {
  public static void main(String[] args) throws URISyntaxException, IOException {

    URI website = new URI("https://file-examples.net/wp-content/uploads/2024/02/SampleTextFile_20kb.txt");

    System.out.println(Paths.get(website.getPath()));

    String fileName = Paths.get(website.getPath()).getFileName().toString();

    try (InputStream in = website.toURL().openStream()) {
      Files.copy(in, Paths.get(fileName), StandardCopyOption.REPLACE_EXISTING);
    }

    String footer = "\n\n(Downloaded from: " + website.toString() + ")";
    Files.write(Paths.get(fileName), footer.getBytes(), StandardOpenOption.APPEND);
  }
}
