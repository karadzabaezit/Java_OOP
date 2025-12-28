import java.util.concurrent.CompletableFuture;

public class BernoulliTask {

  private static int factorial(int n) {
    int result = 1;
    for (int i = 2; i <= n; i++) {
      result *= i;
    }
    return result;
  }

  private static int combination(int n, int k) {
    CompletableFuture<Integer> factN = CompletableFuture.supplyAsync(() -> factorial(n));
    CompletableFuture<Integer> factK = CompletableFuture.supplyAsync(() -> factorial(k));
    CompletableFuture<Integer> factNMinusK = CompletableFuture.supplyAsync(() -> factorial(n - k));

    return factN.thenCombine(factK, (nFact, kFact) -> nFact / (kFact * factNMinusK.join())).join();
  }

  public static void main(String[] args) {
    int n = 10;
    int k = 3;
    double p = 0.4;
    double q = 1 - p;
    CompletableFuture<Integer> futureC = CompletableFuture.supplyAsync(() -> combination(n, k));
    CompletableFuture<Double> futureP = CompletableFuture.supplyAsync(() -> Math.pow(p, k));
    CompletableFuture<Double> futureQ = CompletableFuture.supplyAsync(() -> Math.pow(q, n - k));
    CompletableFuture<Double> result = futureC
        .thenCombine(futureP, (c, pk) -> c * pk)
        .thenCombine(futureQ, (temp, qnk) -> temp * qnk);

    System.out.println("Bernoulli B(p, n, k) = " + result.join());
  }
}
