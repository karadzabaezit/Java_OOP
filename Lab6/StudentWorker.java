import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

class Student {
  String gender;
  String ethnicityGroup;
  String parentalEducation;
  boolean hadLunch;
  boolean completedPreparationCourse;
  int mathScore;
  int readingScore;
  int writingScore;

  public Student(String gender, String ethnicityGroup, String parentalEducation,
      boolean hadLunch, boolean completedPreparationCourse,
      int mathScore, int readingScore, int writingScore) {
    this.gender = gender;
    this.ethnicityGroup = ethnicityGroup;
    this.parentalEducation = parentalEducation;
    this.hadLunch = hadLunch;
    this.completedPreparationCourse = completedPreparationCourse;
    this.mathScore = mathScore;
    this.readingScore = readingScore;
    this.writingScore = writingScore;
  }
}

public class StudentWorker implements V1Interface {
  @Override
  public int getStudentsFromGroupC(Collection<? extends Student> students) {

    int res = 0;

    for (var student : students) {
      if (student.ethnicityGroup.equals("group C")) {
        res++;
      }
    }

    return res;
  }

  public int getStudentsFromGroupCStream(Collection<? extends Student> students) {
    return (int) students
        .stream()
        .filter((student) -> student.ethnicityGroup.equals("group C"))
        .count();
  };

  @Override
  public Collection<Student> getThreeWorstWriting(Collection<? extends Student> students) {
    ArrayList<Student> studentsArr = new ArrayList<>(students);

    studentsArr.sort((a, b) -> Integer.compare(a.writingScore, b.writingScore));

    return studentsArr.subList(0, 3);

  }

  public Collection<Student> getThreeWorstWritingStream(Collection<? extends Student> students) {
    return students
        .stream()
        .sorted((a, b) -> Integer.compare(a.writingScore, b.writingScore))
        .limit(3)
        .collect(Collectors.toList());
  };

  @Override
  public Map<Boolean, Double> getPreparationScoreRatio(Collection<? extends Student> students) {
    Map<Boolean, Double> res = new HashMap<>();

    int withPrepCount = 0;
    int withoutPrepCount = 0;

    double withPrepTotalScore = 0.0;
    double withoutPrepTotalScore = 0.0;

    for (Student student : students) {
      double studentAvgScore = (student.mathScore + student.readingScore + student.writingScore) / 3.0;

      if (student.completedPreparationCourse) {
        withPrepCount++;
        withPrepTotalScore += studentAvgScore;
      } else {
        withoutPrepCount++;
        withoutPrepTotalScore += studentAvgScore;
      }
    }

    res.put(true, withPrepCount > 0 ? withPrepTotalScore / withPrepCount : 0.0);
    res.put(false, withoutPrepCount > 0 ? withoutPrepTotalScore / withoutPrepCount : 0.0);

    return res;
  }

  public Map<Boolean, Double> getPreparationScoreRatioStream(Collection<? extends Student> students) {
    return students.stream()
        .collect(Collectors
            .groupingBy(
                (student) -> student.completedPreparationCourse,
                Collectors.averagingDouble(
                    student -> (student.mathScore + student.readingScore + student.writingScore) / 3.0)));
  };

  public static void main(String[] args) {
    ArrayList<Student> s = new ArrayList<>();

    s.add(new Student("female", "group B", "bachelor's degree", true, false, 72, 72, 74));
    s.add(new Student("female", "group C", "some college", true, true, 69, 90, 88));
    s.add(new Student("female", "group B", "master's degree", true, false, 90, 95, 93));
    s.add(new Student("male", "group A", "associate's degree", false, false, 47, 57, 44));
    s.add(new Student("male", "group C", "some college", true, false, 76, 78, 75));
    s.add(new Student("female", "group B", "associate's degree", true, false, 71, 83, 78));
    s.add(new Student("female", "group B", "some college", true, true, 88, 95, 92));
    s.add(new Student("male", "group B", "some college", false, false, 40, 43, 39));
    s.add(new Student("male", "group D", "high school", false, true, 64, 64, 67));
    s.add(new Student("female", "group B", "high school", false, false, 38, 60, 50));
    s.add(new Student("male", "group C", "associate's degree", true, false, 58, 54, 52));
    s.add(new Student("male", "group D", "associate's degree", true, false, 40, 52, 43));
    s.add(new Student("female", "group B", "high school", true, false, 65, 81, 73));
    s.add(new Student("male", "group A", "some college", true, true, 78, 72, 70));
    s.add(new Student("female", "group A", "master's degree", true, false, 50, 53, 58));
    s.add(new Student("female", "group C", "some high school", true, false, 69, 75, 78));
    s.add(new Student("male", "group C", "high school", true, false, 88, 89, 86));
    s.add(new Student("female", "group B", "some high school", false, false, 18, 32, 28));
    s.add(new Student("male", "group C", "master's degree", false, true, 46, 42, 46));
    s.add(new Student("female", "group C", "associate's degree", false, false, 54, 58, 61));
    s.add(new Student("male", "group D", "high school", true, false, 66, 69, 63));
    s.add(new Student("female", "group B", "some college", false, true, 65, 75, 70));
    s.add(new Student("male", "group D", "some college", true, false, 44, 54, 53));
    s.add(new Student("female", "group C", "some high school", true, false, 69, 73, 73));
    s.add(new Student("male", "group D", "bachelor's degree", false, true, 74, 71, 80));

    StudentWorker worker = new StudentWorker();

    System.out.println("=== ЗАДАЧА 1: Студенты из группы C ===");
    int groupCCount = worker.getStudentsFromGroupC(s);
    int groupCCountStream = worker.getStudentsFromGroupCStream(s);
    System.out.println("Стандартное: " + groupCCount);
    System.out.println("Stream API: " + groupCCountStream);

    System.out.println("\n=== ЗАДАЧА 2: Три худших по письму ===");
    Collection<Student> worstStudents = worker.getThreeWorstWriting(s);
    Collection<Student> worstStudentsStream = worker.getThreeWorstWritingStream(s);
    System.out.println("Стандартное:");
    worstStudents.forEach(stud -> System.out.println("Score: " + stud.writingScore));
    System.out.println("Stream API:");
    worstStudentsStream.forEach(stud -> System.out.println("Score: " + stud.writingScore));

    System.out.println("\n=== ЗАДАЧА 3: Средние баллы по подготовке ===");
    Map<Boolean, Double> ratios = worker.getPreparationScoreRatio(s);
    Map<Boolean, Double> ratiosStream = worker.getPreparationScoreRatioStream(s);
    System.out.println("Стандартное:");
    ratios.forEach((k, v) -> System.out.printf("Подготовка %s: %.2f%n", k ? "есть" : "нет", v));
    System.out.println("Stream API:");
    ratiosStream.forEach((k, v) -> System.out.printf("Подготовка %s: %.2f%n", k ? "есть" : "нет", v));
  }
}