import java.io.*;
import java.util.Scanner;
import java.util.function.Function;

class TextFormatter implements Serializable {
    private String text;
    private String alignment;
    private int width;

    public TextFormatter(String text, String alignment, int width) {
        this.text = text;
        this.alignment = alignment.toLowerCase();
        this.width = width;
    }

    public String format() {
        StringBuilder result = new StringBuilder();

        String normalized = text.replaceAll("[\\s\\n]+", " ").trim();
        String[] words = normalized.split(" ");
        StringBuilder currentLine = new StringBuilder();

        for (String word : words) {
            if (word.isEmpty())
                continue;

            if (word.length() > width) {
                if (currentLine.length() > 0) {
                    result.append(align(currentLine.toString().trim())).append("\n");
                    currentLine.setLength(0);
                }
                result.append(word).append("\n");
                continue;
            }

            if (currentLine.length() + word.length() + 1 > width) {
                result.append(align(currentLine.toString().trim())).append("\n");
                currentLine.setLength(0);
            }

            currentLine.append(word).append(" ");
        }

        if (currentLine.length() > 0)
            result.append(align(currentLine.toString().trim())).append("\n");

        return result.toString();
    }

    private String align(String line) {
        if (line.isEmpty())
            return "";

        switch (alignment) {
            case "left" -> {
                return line + " ".repeat(Math.max(0, width - line.length()));
            }
            case "right" -> {
                return " ".repeat(Math.max(0, width - line.length())) + line;
            }
            case "center" -> {
                int totalPad = Math.max(0, width - line.length());
                int leftPad = totalPad / 2;
                int rightPad = totalPad - leftPad;
                return " ".repeat(leftPad) + line + " ".repeat(rightPad);
            }
            case "justify" -> {
                String[] parts = line.split(" ");

                if (parts.length == 1)
                    return line;

                int totalSpaces = width - line.replace(" ", "").length();
                int baseSpaces = totalSpaces / (parts.length - 1);
                int extra = totalSpaces % (parts.length - 1);
                StringBuilder sb = new StringBuilder();

                for (int i = 0; i < parts.length; i++) {
                    sb.append(parts[i]);
                    if (i < parts.length - 1)
                        sb.append(" ".repeat(baseSpaces + (i < extra ? 1 : 0)));
                }

                return sb.toString();
            }
            default -> {
                return line;
            }
        }
    }
}

public class Main {
    static Scanner sc = new Scanner(System.in);

    static String getMultiLineText() {
        System.out.println("Enter text (empty line to finish):");
        StringBuilder text = new StringBuilder();

        while (true) {
            String line = sc.nextLine().trim();

            if (line.isEmpty() || line.equalsIgnoreCase("exit")) {
                break;
            }

            text.append(line).append("\n");
        }

        return text.toString().trim();
    }

    static <T> T input(String msg, Function<String, T> parser) {
        while (true) {
            try {
                System.out.print(msg);
                String input = sc.nextLine().trim();
                return parser.apply(input);
            } catch (Exception e) {
                System.out.println("Invalid input. Please try again. " + e.getMessage());
            }
        }
    }

    static void print(String str) {
        System.out.println(str);
    }

    public static void main(String[] args) {
        String mode = input("Mode (ser / deser): ", s -> s.trim());

        try {
            if (mode.equalsIgnoreCase("ser")) {
                String text = getMultiLineText();
                String alignment = input("Alignment (left / right / center / justify): ", s -> s.trim());
                int width = input("Width: ", Integer::parseInt);
                String path = input("Path to file for serialization: ", s -> s);

                try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path))) {
                    oos.writeObject(new TextFormatter(text, alignment, width));
                }

                print("Object serialized successfully!");
            } else if (mode.equalsIgnoreCase("deser")) {
                String inputPath = input("Path to serialized file: ", s -> s);
                String outputPath = input("Path to .txt output file: ", s -> s);

                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(inputPath))) {
                    TextFormatter tf = (TextFormatter) ois.readObject();
                    String result = tf.format();

                    try (BufferedWriter bw = new BufferedWriter(new FileWriter(outputPath))) {
                        bw.write(result);
                    }

                    print("Formatted text:");
                    print(result);
                }
                print("Text formatted and saved to " + outputPath);

            } else {
                print("Unknown mode!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            sc.close();
        }
    }
}