import java.util.concurrent.locks.ReentrantLock;

public class AlphabetPrinter {

  private final ReentrantLock lock;
  private final char[] alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
  private int index = 0;
  private volatile boolean finished = false;

  public AlphabetPrinter(boolean fair) {
    this.lock = new ReentrantLock(fair);
  }

  class Worker extends Thread {
    public Worker(int id) {
      super("Thread-" + id);
    }

    @Override
    public void run() {
      while (!finished) {
        lock.lock();
        try {
          if (index >= alphabet.length) {
            finished = true;
            return;
          }

          System.out.println(getName() + " prints: " + alphabet[index]);
          index++;

          Thread.sleep(120);
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        } finally {
          lock.unlock();
        }
      }
    }
  }

  public void start() {
    new Worker(1).start();
    new Worker(2).start();
    new Worker(3).start();
  }

  public static void main(String[] args) {
    AlphabetPrinter printer = new AlphabetPrinter(false);
    printer.start();
  }

}
