import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;

public class ProducerConsumer {

  private static final int MAX_SIZE = 5;
  private final Queue<Integer> queue = new LinkedList<>();

  class Producer extends Thread {
    private final Random random = new Random();

    @Override
    public void run() {
      try {
        while (true) {
          synchronized (queue) {
            while (!queue.isEmpty()) {
              queue.wait();
            }

            int value = random.nextInt(100);
            queue.add(value);
            System.out.println("Producer produced: " + value);
            Thread.sleep(100);

            queue.notifyAll();
            queue.wait();
          }
        }
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    }
  }

  class Consumer extends Thread {
    @Override
    public void run() {
      try {
        while (true) {
          synchronized (queue) {
            while (queue.isEmpty()) {
              queue.wait();
            }

            int value = queue.poll();
            System.out.println("Consumer consumed: " + value);
            Thread.sleep(100);

            queue.notifyAll();
            queue.wait();
          }
        }
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    }
  }

  public static void main(String[] args) {
    ProducerConsumer producerConsumer = new ProducerConsumer();
    producerConsumer.new Producer().start();
    producerConsumer.new Consumer().start();
  }
}
