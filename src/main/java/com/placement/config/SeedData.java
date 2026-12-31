package com.placement.config;

import com.placement.entity.*;
import com.placement.repository.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
class SeedData {
    @Bean
    CommandLineRunner seed(
            UserRepository users,
            JobRepository jobs,
            QuizRepository quizzes,
            QuestionRepository questions,
            PasswordEncoder encoder,
            @Value("${app.admin-email}") String adminEmail,
            @Value("${app.admin-password}") String adminPassword,
            @Value("${app.seed-demo}") boolean demo) {
        return args -> {
            if (!adminPassword.isBlank() && users.findByEmail(adminEmail.toLowerCase()).isEmpty()) {
                if (adminPassword.length() < 12)
                    throw new IllegalArgumentException("ADMIN_PASSWORD: at least 12 characters");
                User a = new User();
                a.name = "Placement Administrator";
                a.email = adminEmail.toLowerCase();
                a.role = "ADMIN";
                a.passwordHash = encoder.encode(adminPassword);
                users.save(a);
            }
            if (quizzes.count() == 0) {
                addQuiz(
                        quizzes,
                        questions,
                        "Java Fundamentals",
                        new String[][] {
                            {
                                "Which keyword extends a class?",
                                "extends",
                                "implements",
                                "class",
                                "super"
                            },
                            {
                                "Which collection prevents duplicates?",
                                "HashSet",
                                "ArrayList",
                                "LinkedList",
                                "Vector"
                            },
                            {"What does JVM execute?", "Bytecode", "SQL", "CSS", "HTML"},
                            {
                                "What hides internal object state?",
                                "Encapsulation",
                                "Overloading",
                                "Inheritance",
                                "Compilation"
                            },
                            {"Which keyword creates an object?", "new", "void", "static", "return"}
                        });
                addQuiz(
                        quizzes,
                        questions,
                        "SQL and Databases",
                        new String[][] {
                            {"Which command reads records?", "SELECT", "DROP", "UPDATE", "INSERT"},
                            {
                                "Which clause filters rows?",
                                "WHERE",
                                "ORDER BY",
                                "GROUP BY",
                                "LIMIT"
                            },
                            {
                                "Which key uniquely identifies a row?",
                                "Primary key",
                                "Foreign key",
                                "Index name",
                                "Column alias"
                            },
                            {"Which aggregate counts rows?", "COUNT", "SUM", "AVG", "MAX"},
                            {
                                "Which join includes matching rows only?",
                                "INNER JOIN",
                                "LEFT JOIN",
                                "FULL JOIN",
                                "CROSS JOIN"
                            }
                        });
                addQuiz(
                        quizzes,
                        questions,
                        "Aptitude Practice",
                        new String[][] {
                            {"20% of 150 is?", "30", "20", "25", "40"},
                            {"Next: 2,4,8,16?", "32", "20", "24", "30"},
                            {"Average of 4,6,8?", "6", "4", "8", "10"},
                            {"Ratio 2:3, total 25. Smaller part?", "10", "15", "5", "12"},
                            {"Speed 60 km/h for 2 h?", "120 km", "60 km", "30 km", "90 km"}
                        });
            }
            PracticeQuestionBank.expand(quizzes, questions);
            if (demo && jobs.count() == 0) {
                String[] names = {
                    "BluePeak",
                    "Northstar",
                    "CloudForge",
                    "NovaWorks",
                    "PixelCraft",
                    "Vertex Digital",
                    "Orbit Systems",
                    "CodeHarbor",
                    "DataBridge",
                    "BrightByte",
                    "Cedar Labs",
                    "Skyline Tech",
                    "Silverline",
                    "MatrixSoft",
                    "Prism Technologies",
                    "NextWave",
                    "NexaLogic",
                    "SageTech",
                    "MapleWorks",
                    "Zenith Labs",
                    "Fusion Systems",
                    "InfraCore",
                    "LogicNest",
                    "AstraCode",
                    "SparkEdge",
                    "ByteSpring",
                    "Kite Solutions",
                    "Pioneer IT",
                    "Cobalt Labs",
                    "Evergreen Digital"
                };
                String[] cities = {"Pune", "Bengaluru", "Hyderabad", "Mumbai"};
                for (int n = 0; n < names.length; n++) {
                    User c = new User();
                    c.name = names[n];
                    c.email = "demo-company-" + n + "@example.invalid";
                    c.role = "COMPANY";
                    c.passwordHash = encoder.encode(java.util.UUID.randomUUID().toString());
                    users.save(c);
                    Job j = new Job();
                    j.companyId = c.id;
                    j.company = c.name;
                    j.title =
                            n % 3 == 0
                                    ? "Java Backend Developer"
                                    : n % 3 == 1 ? "Software Engineer" : "Web Development Intern";
                    j.location = cities[n % 4];
                    j.skills = n % 3 == 2 ? "HTML, CSS, JavaScript" : "Java, Spring Boot, SQL";
                    j.salary = n % 3 == 2 ? "₹15,000/month" : "₹4–6 LPA";
                    j.type = n % 3 == 2 ? "Internship" : "Full Time";
                    j.minCgpa = 6;
                    j.description =
                            "Illustrative campus recruitment listing; not a verified vacancy.";
                    jobs.save(j);
                }
            }
        };
    }

    private void addQuiz(
            QuizRepository quizzes, QuestionRepository questions, String title, String[][] rows) {
        Quiz q = new Quiz();
        q.title = title;
        quizzes.save(q);
        for (int i = 0; i < rows.length; i++) {
            String[] r = rows[i];
            Question x = new Question();
            x.quizId = q.id;
            x.prompt = r[0];
            String[] options = {r[1], r[2], r[3], r[4]};
            java.util.Collections.rotate(java.util.Arrays.asList(options), i % 4);
            x.optionA = options[0];
            x.optionB = options[1];
            x.optionC = options[2];
            x.optionD = options[3];
            x.correct = i % 4;
            questions.save(x);
        }
    }
}
