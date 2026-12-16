import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** GPA rules, independent of the user interface. */
public final class GpaCalculator {
    public static final BigDecimal PASSING_GPA = new BigDecimal("2.000");

    /** gpa is null when there are no countable credit hours. */
    public record Summary(BigDecimal hours, BigDecimal points, BigDecimal gpa) {
        public String status() {
            if (gpa == null) return "—";
            return gpa.compareTo(PASSING_GPA) >= 0 ? "Pass (ناجح)" : "Fail (راسب)";
        }
    }

    private GpaCalculator() { }

    public static Summary summarize(List<Course> courses, int decimals) {
        BigDecimal hours = BigDecimal.ZERO;
        BigDecimal points = BigDecimal.ZERO;
        for (Course c : courses) {
            if (!c.grade().countsInGpa()) continue;
            hours = hours.add(c.creditHours());
            points = points.add(c.totalPoints());
        }
        BigDecimal gpa = hours.signum() == 0
                ? null
                : points.divide(hours, decimals, RoundingMode.HALF_UP);
        return new Summary(hours, points, gpa);
    }
}
