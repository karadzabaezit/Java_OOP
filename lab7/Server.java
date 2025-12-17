import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class Server {
  final private static int MAX_CLIENTS = 2;
  final private static int ATTEMPTS = 4;
  static ArrayList<PlayerData> players = new ArrayList<>();

  public static void main(String[] args) throws Exception {

    try (ServerSocket serverSocket = new ServerSocket(8080)) {
      System.out.println("Server started on port 8080");

      while (players.size() < MAX_CLIENTS) {
        System.out.println("Waiting for clients to connect..." + players.size() + "/" + MAX_CLIENTS);
        Socket socket = serverSocket.accept();
        try {
          PlayerData newPlayer = new PlayerData(socket);
          players.add(newPlayer);
        } catch (PlayerLeftException e) {
          players.removeIf(player -> player.getSocket() == socket);
          socket.close();
          continue;
        }

        System.out.println("Client connected: " + players.get(players.size() - 1).getName());
      }

      System.out.println("All players connected: " + players.stream().map(PlayerData::getName).toList().toString()
          + " Starting the game...");
      sendToAll(("---" + players.get(0).getName() + " vs " + players.get(1).getName() + "---").toUpperCase());

      try {
        playGame();
      } catch (PlayerLeftException e) {
        sendToAll("Game ended: " + e.getMessage());
      }

      players.forEach(p -> {
        try {
          p.getSocket().close();
        } catch (Exception ignored) {
        }
      });
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  static void playGame() throws PlayerLeftException {
    int mistakes = 0;
    int wordChooserIndex = new Random().nextInt(MAX_CLIENTS);
    PlayerData wordChooser = players.get(wordChooserIndex);
    PlayerData guesser = players.get(wordChooserIndex == 0 ? 1 : 0);

    sendToAll(wordChooser.getName() + " is choosing a word...");

    wordChooser.message("Enter the word:");
    String chosenWord = wordChooser.getInput();

    StringBuilder hiddenWord = new StringBuilder("*".repeat(chosenWord.length()));
    sendToAll("\n==========================");
    sendToAll("Word to guess: " + hiddenWord.toString());

    while (mistakes < ATTEMPTS) {
      if (hiddenWord.toString().equals(chosenWord)) {
        sendToAll(guesser.getName() + " has guessed the word: " + chosenWord);
        guesser.message("\nCongratulations! You've guessed the word!");
        wordChooser.message("You lost!");
        return;
      }

      guesser.message("Enter the LETTER:");
      String letter = guesser.getInput();

      if (!letter.matches("[a-zA-Z]")) {
        guesser.message("Please enter a single letter.");
        continue;
      }

      if (showGuessed(hiddenWord, chosenWord, letter)) {
        guesser.message("Good guess!");
        wordChooser.message(guesser.getName() + " guessed letter: " + letter);
        sendToAll(hiddenWord.toString());
      } else {
        mistakes++;
        printHangman(mistakes);
        guesser.message("Wrong guess!");
        wordChooser.message(guesser.getName() + " entered wrong letter: " + letter);
      }
    }

    sendToAll(guesser.getName() + " has run out of attempts! The word was: " + chosenWord);
  }

  static void sendToAll(String msg) {
    players.forEach(player -> player.message(msg));
  }

  static Boolean showGuessed(StringBuilder hiddenWord, String initialWord, String letter) {
    Boolean isGuessed = false;

    for (int i = 0; i < hiddenWord.length(); i++) {
      if (initialWord.toLowerCase().charAt(i) == letter.toLowerCase().charAt(0)) {
        hiddenWord.setCharAt(i, initialWord.charAt(i));
        isGuessed = true;
      }
    }

    return isGuessed;
  }

  static void printHangman(int mistakes) {
    StringBuilder hangman = new StringBuilder();
    hangman.append("  +---+\r\n");
    hangman.append(mistakes >= 1 ? "  |   |\r\n" : "      |\r\n");
    hangman.append(mistakes >= 2 ? "  O   |\r\n" : "      |\r\n");
    hangman.append(mistakes >= 3 ? " /|\\  |\r\n" : "      |\r\n");
    hangman.append(mistakes >= 4 ? " / \\  |\r\n" : "      |\r\n");
    hangman.append("      |\r\n");
    hangman.append("=========\r\n");
    sendToAll(hangman.toString());
  }
}

class PlayerData {
  private Socket socket;
  private String name;
  private PrintWriter printer;
  private Scanner scanner;

  PlayerData(Socket socket) throws Exception {
    this.socket = socket;
    this.printer = new PrintWriter(socket.getOutputStream(), true);
    this.scanner = new Scanner(socket.getInputStream());
    this.message("EXIT to quit at any time.");
    this.name = this.inputName();
    this.printer.println("Welcome " + this.name + "!");
  }

  String inputName() throws PlayerLeftException {
    while (true) {
      this.printer.println("Enter your name: ");
      String name = this.getInput();
      if (name.matches("\\w+")) {
        this.name = name;
        return name;
      } else {
        this.printer.println("Invalid name. Please use only letters, digits, and underscores.");
      }
    }
  }

  Socket getSocket() {
    return socket;
  }

  String getName() {
    return name;
  }

  void message(String msg) {
    printer.println(msg);
  }

  String getInput() throws PlayerLeftException {
    try {
      String string = scanner.nextLine();
      if (string.equalsIgnoreCase("EXIT")) {
        throw new PlayerLeftException(this.name + " left the game.");
      }
      return string;
    } catch (Exception e) {
      throw new PlayerLeftException(this.name + " disconnected.");
    }
  }
}

class PlayerLeftException extends Exception {
  public PlayerLeftException(String msg) {
    super(msg);
  }
}
