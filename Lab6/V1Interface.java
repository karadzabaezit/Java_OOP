import java.util.Collection;
import java.util.Map;

public interface V1Interface {
  int getStudentsFromGroupC(Collection<? extends Student> students);

  Collection<Student> getThreeWorstWriting(Collection<? extends Student> students);

  Map<Boolean, Double> getPreparationScoreRatio(Collection<? extends Student> students);
}