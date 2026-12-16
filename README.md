# GPA & CGPA Calculator

A desktop GPA calculator built with Java Swing, using a soft (Neumorphic) design. It follows the university 4.000 grading scale.

![GPA Calculator preview](gpa-preview.png)

## Requirements

- JDK 17 or newer

## Run

Open a terminal in this folder and run:

```
javac -encoding UTF-8 *.java
java Main
```

## How to use

1. Choose the **semester**, then enter the **course name**, **credit hours** and **grade**.
2. Click **Add Course** (or press Enter).
3. Click **Calculate GPA** to see the Semester GPA, the Cumulative GPA, total hours and total points.
4. Select a row and click **Delete Selected** to remove a course, or **Clear All** to start over.

Tick **Special grades** to show `IC`, `DN`, `W`, `P`, `ExA`, `AuP` and `AuF` in the grade list.

## Grading scale

| Grade | Points | Grade | Points |
| ----- | ------ | ----- | ------ |
| A+    | 4.000  | C+    | 2.667  |
| A     | 3.667  | C     | 2.333  |
| B+    | 3.333  | D     | 2.000  |
| B     | 3.000  | F     | 0.000  |

- `IC`, `DN`, `W`, `P` and `ExA` count as 0.000 points, and their hours count in the GPA.
- `AuP` and `AuF` have no points and are left out of the GPA.

## Calculation rules

- Course points = grade points x credit hours
- GPA = total course points / total credit hours, rounded to 3 decimals
- Semester GPA uses the courses in the selected semester; CGPA uses all courses
- Passing minimum: 2.000 (D)

## Project structure

| File                      | Purpose                                      |
| ------------------------- | -------------------------------------------- |
| `Main.java`               | Starts the application                       |
| `GpaCalculatorFrame.java` | Main window and button actions               |
| `Theme.java`              | Colors, fonts and reusable styled components |
| `GradeScale.java`         | Grades, descriptions and point values        |
| `GpaCalculator.java`      | GPA calculation and pass/fail status         |
| `Course.java`             | One course (semester, name, hours, grade)    |
| `CourseTableModel.java`   | Data behind the course table                 |

## Customizing

- To leave a grade out of the GPA (for example `W`), set its points to `null` in `GradeScale.java`.
- To change the number of decimals, edit the `3` in `calculate()` in `GpaCalculatorFrame.java`.
