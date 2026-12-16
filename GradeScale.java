import java.math.BigDecimal;

/** The university 4.000 grading scale. */
public enum GradeScale {
    // symbol, Arabic description, points (null = not part of GPA)
    A_PLUS("A+", "ممتاز", "4.000"),
    A("A", "ممتاز", "3.667"),
    B_PLUS("B+", "جيد جدا", "3.333"),
    B("B", "جيد جدا", "3.000"),
    C_PLUS("C+", "جيد", "2.667"),
    C("C", "جيد", "2.333"),
    D("D", "مقبول", "2.000"),
    F("F", "راسب", "0.000"),
    IC("IC", "غير مكتمل", "0.000"),
    DN("DN", "محروم", "0.000"),
    W("W", "منسحب", "0.000"),
    P("P", "مؤجل", "0.000"),
    EXA("ExA", "غياب بعذر", "0.000"),
    AUP("AuP", "ناجح حضور", null),
    AUF("AuF", "راسب حضور", null);

    private final String symbol;
    private final String arabic;
    private final BigDecimal points;

    GradeScale(String symbol, String arabic, String points) {
        this.symbol = symbol;
        this.arabic = arabic;
        this.points = points == null ? null : new BigDecimal(points);
    }

    public String symbol() { return symbol; }
    public BigDecimal points() { return points; }

    /** To exclude a grade (e.g. W) from the GPA, give it null points above. */
    public boolean countsInGpa() { return points != null; }

    @Override
    public String toString() { return symbol + " - " + arabic; }
}
