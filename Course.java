import java.math.BigDecimal;

/** One registered course (immutable). */
public record Course(int semester, String name, BigDecimal creditHours, GradeScale grade) {

    /** Grade points x credit hours, or null for audit grades. */
    public BigDecimal totalPoints() {
        return grade.countsInGpa() ? grade.points().multiply(creditHours) : null;
    }
}
