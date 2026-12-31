package com.placement.config;

import com.placement.entity.*;
import com.placement.repository.*;
import java.util.*;

// Adds missing practice questions to existing databases without deleting records.
final class PracticeQuestionBank {
    private PracticeQuestionBank() {}
    static void expand(QuizRepository quizzes, QuestionRepository questions) {
        expandQuiz(quizzes, questions, "Java Fundamentals", new String[] {"extends declares class inheritance.", "A HashSet stores unique elements.", "The JVM runs compiled Java bytecode.", "Encapsulation protects internal state behind a defined interface.", "new creates an instance."}, new String[][] {
            {"What is the size of an int in Java?", "32 bits", "16 bits", "64 bits", "8 bits", "Java int is a signed 32-bit primitive."},
            {"Which method is the entry point of a Java application?", "main", "start", "run", "init", "The JVM starts a conventional Java application through main."},
            {"Which value does a boolean variable hold?", "true or false", "0 to 255", "Any string", "Any integer", "boolean represents one of two logical values."},
            {"What is method overloading?", "Same name with different parameter lists", "Same signature in a subclass", "Changing only return type", "Deleting a method", "Overload resolution uses the parameter list."},
            {"What does final on a variable prevent?", "Reassigning it", "Reading it", "Passing it to a method", "Declaring it locally", "A final variable cannot be assigned again once initialized."},
            {"Which block runs after try in normal execution even when an exception occurs?", "finally", "catch only", "class", "switch", "finally executes after try/catch under normal JVM execution."},
            {"Which interface preserves order and permits duplicates?", "List", "Set", "Map", "Comparator", "List represents an ordered sequence and allows duplicates."},
            {"Which comparison checks String content?", "equals()", "==", "hashCode() alone", "compareTo() > 0", "equals compares the characters; == compares references."},
            {"What is the output of 7 / 2 using int operands?", "3", "3.5", "4", "2", "Integer division truncates toward zero."},
            {"Which access modifier restricts access to the declaring class?", "private", "public", "protected", "static", "private is the most restrictive access modifier."},
            {"What is autoboxing?", "Automatic primitive-to-wrapper conversion", "Automatic array sorting", "Casting any class to another", "Unpacking a ZIP", "For example, int can be boxed automatically to Integer."},
            {"Which keyword calls the parent constructor?", "super", "this", "extends", "new", "super(...) invokes a superclass constructor."},
            {"What does a HashMap use to locate a key efficiently?", "hashCode and equals", "Only insertion order", "Index position", "Only toString", "Hashing selects a bucket and equality identifies matching keys."},
            {"What does volatile guarantee for a field?", "Visibility of writes across threads", "Atomicity of increment", "Mutual exclusion", "No garbage collection", "volatile establishes visibility, not atomic read-modify-write operations."},
            {"What is a checked exception?", "One that must be caught or declared", "Any RuntimeException", "An error never caught", "A compilation warning only", "Checked exceptions are subject to compile-time handling rules."},
            {"What does a stream filter operation do?", "Keeps elements matching a predicate", "Sorts all elements", "Changes every element", "Returns the first element only", "filter creates a stream of elements that satisfy its predicate."},
            {"Which functional interface accepts a value and returns a boolean?", "Predicate", "Consumer", "Supplier", "Runnable", "Predicate<T> has the test method returning boolean."},
            {"What happens when a try-with-resources block exits?", "AutoCloseable resources are closed", "All exceptions are ignored", "Objects become immutable", "It restarts the thread", "The compiler arranges resource closing when the block exits."},
            {"What is an immutable object?", "An object whose state cannot change after construction", "An object with no methods", "An object stored only on the stack", "An object whose class must be abstract", "Immutable objects expose no way to change their state."},
            {"What does synchronized provide when threads use the same monitor?", "Mutual exclusion and visibility", "Parallel execution of the same critical section", "Automatic exception recovery", "Infinite thread creation", "Monitor locking serializes critical sections and establishes visibility."}
        });
        expandQuiz(quizzes, questions, "SQL and Databases", new String[] {"SELECT retrieves rows.", "WHERE filters rows before grouping.", "A primary key uniquely identifies a row.", "COUNT(*) counts rows.", "INNER JOIN returns rows with matching join conditions."}, new String[][] {
            {"Which SQL command adds new rows?", "INSERT", "ALTER", "SELECT", "TRUNCATE", "INSERT creates rows in a table."},
            {"Which clause sorts query results?", "ORDER BY", "WHERE", "HAVING", "DISTINCT", "ORDER BY specifies the sorting expressions."},
            {"What does NULL represent?", "An unknown or absent value", "Always zero", "An empty string", "A duplicate record", "NULL does not represent zero or a normal string."},
            {"Which clause groups rows for aggregate calculations?", "GROUP BY", "WHERE", "LIMIT", "UNION", "GROUP BY partitions rows into groups."},
            {"Which JOIN keeps all left table rows?", "LEFT JOIN", "INNER JOIN", "CROSS JOIN", "RIGHT JOIN", "LEFT JOIN retains left rows even without a matching right row."},
            {"What does DISTINCT remove from a result?", "Duplicate result rows", "All null values", "All joins", "Column names", "DISTINCT returns unique combinations of the selected columns."},
            {"Which command modifies existing rows?", "UPDATE", "INSERT", "CREATE", "GRANT", "UPDATE changes existing rows selected by a condition."},
            {"Which constraint prevents missing values in a column?", "NOT NULL", "DEFAULT", "FOREIGN KEY", "INDEX", "NOT NULL requires a non-null value."},
            {"What does a foreign key enforce?", "Referential integrity", "Descending sort", "Automatic indexing of every column", "Unique values in every row", "A foreign key references a valid key in another or the same table."},
            {"Which aggregate calculates an arithmetic mean?", "AVG", "COUNT", "MIN", "SUM", "AVG computes the mean of non-null input values."},
            {"Which clause filters aggregate groups?", "HAVING", "WHERE", "OFFSET", "JOIN", "HAVING applies conditions after grouping."},
            {"What is the result of COUNT(column) for NULL values?", "They are excluded", "They count twice", "They count as zero-valued rows", "They cause an error", "COUNT(column) counts only non-null values."},
            {"Which SQL set operator preserves duplicates?", "UNION ALL", "UNION", "INTERSECT", "EXCEPT", "UNION ALL concatenates results without deduplication."},
            {"What does COMMIT do?", "Makes the transaction permanent", "Undoes all changes", "Deletes the database", "Creates a new table", "COMMIT completes a transaction and persists its changes."},
            {"What is a database index primarily used for?", "Speeding up relevant queries", "Encrypting every row", "Replacing all constraints", "Eliminating storage use", "Indexes can improve lookup performance but cost storage and write work."},
            {"Which technique helps prevent SQL injection?", "Parameterized queries", "String concatenation", "Longer table names", "Disabling indexes", "Bound parameters keep values separate from SQL syntax."},
            {"Which window function assigns unique sequential row numbers per partition?", "ROW_NUMBER", "RANK", "SUM", "COUNT", "ROW_NUMBER numbers each row according to the window order."},
            {"In PostgreSQL, which isolation level provides a serializable outcome or a serialization failure?", "SERIALIZABLE", "READ COMMITTED", "READ UNCOMMITTED", "REPEATABLE READ", "SERIALIZABLE protects against serialization anomalies; transactions may need retries."},
            {"What does a correlated subquery reference?", "A column from the outer query", "Only constant literals", "A database password", "Only its own local table", "A correlated subquery depends on values from the outer query."},
            {"What is a common purpose of third normal form?", "Reducing transitive dependency of non-key attributes", "Duplicating every table", "Removing every primary key", "Increasing redundant data", "3NF reduces dependencies of non-key attributes on other non-key attributes."}
        });
        expandQuiz(quizzes, questions, "Aptitude Practice", new String[] {"0.20 × 150 = 30.", "Each term is twice the preceding term.", "(4 + 6 + 8) / 3 = 6.", "25 × 2/5 = 10.", "Distance equals 60 × 2 = 120 km."}, new String[][] {
            {"What is 15% of 240?", "36", "24", "48", "32", "0.15 × 240 = 36."},
            {"What is the next term: 3, 6, 9, 12?", "15", "14", "18", "21", "The sequence increases by 3."},
            {"If 6 pens cost 90 rupees, what do 4 cost?", "60 rupees", "45 rupees", "70 rupees", "75 rupees", "One pen costs 15; four cost 60."},
            {"A product priced at 800 has a 10% discount. Final price?", "720", "780", "700", "880", "Discount is 80; subtract from 800."},
            {"What is the average of 10, 20, 30, 40?", "25", "20", "30", "35", "Sum 100 divided by four is 25."},
            {"What is 3/4 expressed as a percentage?", "75%", "70%", "80%", "60%", "3 divided by 4 equals 0.75."},
            {"A car travels 180 km in 3 hours. Average speed?", "60 km/h", "45 km/h", "90 km/h", "30 km/h", "Speed equals distance divided by time."},
            {"A sum of 120 is split in ratio 1:3. Larger share?", "90", "30", "80", "60", "Four total parts, so the larger share is 3 × 30."},
            {"A number increases by 20% from 150. New number?", "180", "170", "200", "175", "20% of 150 is 30; add it."},
            {"Simple interest on 5000 at 8% annually for 2 years?", "800", "400", "1000", "600", "Simple interest = 5000 × 0.08 × 2."},
            {"A train 100 m long passes a pole at 10 m/s. Time?", "10 s", "20 s", "5 s", "15 s", "It must travel its own length: 100 / 10."},
            {"If 8 workers finish a job in 12 days, how many days for 6 at equal rates?", "16", "9", "18", "14", "Total work is 96 worker-days; divide by six."},
            {"A fair die is rolled. Probability of an even number?", "1/2", "1/3", "1/6", "2/3", "Three of six equally likely outcomes are even."},
            {"An item costs 100 and sells for 125. Profit percentage?", "25%", "20%", "125%", "15%", "Profit is 25 relative to cost 100."},
            {"A can complete a job in 6 days, B in 12 days. Together?", "4 days", "9 days", "3 days", "6 days", "Combined daily rate is 1/6 + 1/12 = 1/4."},
            {"A value rises 20% then falls 20%. Net change?", "4% decrease", "No change", "4% increase", "8% decrease", "1.2 × 0.8 = 0.96, a four percent loss."},
            {"How many ways to arrange 4 distinct books in a row?", "24", "16", "12", "8", "4 factorial equals 4 × 3 × 2 × 1."},
            {"Two fair coins are tossed. Probability of exactly one head?", "1/2", "1/4", "3/4", "1", "HT and TH are two of four equally likely outcomes."},
            {"A 20 L mixture contains 25% water. How much pure water is needed to make it 40% water?", "5 L", "3 L", "8 L", "10 L", "Solve (5+x)/(20+x)=0.4, giving x=5."},
            {"A person travels equal distances at 40 and 60 km/h. Average speed?", "48 km/h", "50 km/h", "45 km/h", "52 km/h", "For equal distances, average speed is 2ab/(a+b) = 48."}
        });
    }

    private static void expandQuiz(QuizRepository quizzes, QuestionRepository questions,
            String title, String[] originalExplanations, String[][] rows) {
        Quiz quiz = quizzes.findAll().stream().filter(q -> title.equals(q.title)).findFirst().orElse(null);
        if (quiz == null) return;
        if (quiz.minutes < 30) {
            quiz.minutes = 30;
            quizzes.save(quiz);
        }
        List<Question> existing = questions.findByQuizIdOrderById(quiz.id);
        Set<String> prompts = new HashSet<>();
        for (int i = 0; i < existing.size(); i++) {
            Question q = existing.get(i);
            prompts.add(q.prompt);
            if (i < originalExplanations.length && q.explanation == null) {
                q.explanation = originalExplanations[i];
                questions.save(q);
            }
        }
        for (int i = 0; i < rows.length; i++) {
            String[] row = rows[i];
            if (!prompts.add(row[0])) continue;
            Question q = new Question();
            q.quizId = quiz.id;
            q.prompt = row[0];
            List<String> options = new ArrayList<>(List.of(row[1], row[2], row[3], row[4]));
            Collections.rotate(options, i % 4);
            q.optionA = options.get(0);
            q.optionB = options.get(1);
            q.optionC = options.get(2);
            q.optionD = options.get(3);
            q.correct = i % 4;
            q.explanation = row[5];
            questions.save(q);
        }
    }
}
