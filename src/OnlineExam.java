import java.sql.*;
import java.util.Scanner;

public class OnlineExam {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("===== ONLINE EXAM PLATFORM =====");
            System.out.println("1. Teacher Login");
            System.out.println("2. Teacher Registration");
            System.out.println("3. Student Login");
            System.out.println("4. Student Registration");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1 -> teacherMenu();
                case 2 -> registerTeacher();
                case 3 -> studentMenu();
                case 4 -> registerStudent();
                case 5 -> { System.out.println("Exiting..."); return; }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    // ================= Teacher =================
    static void registerTeacher() {
        try (Connection con = DBConnection.getConnection()) {
            System.out.print("Enter Name: ");
            String name = sc.nextLine();
            System.out.print("Enter Username: ");
            String username = sc.nextLine();
            System.out.print("Enter Password: ");
            String password = sc.nextLine();

            String sql = "INSERT INTO teachers (name, username, password) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.executeUpdate();
            System.out.println("Teacher registered successfully!");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static boolean loginTeacher(String username, String password) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT * FROM teachers WHERE username=? AND password=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    static void teacherMenu() {
        System.out.print("Enter username: ");
        String username = sc.nextLine();
        System.out.print("Enter password: ");
        String password = sc.nextLine();

        if (!loginTeacher(username, password)) {
            System.out.println("Login failed!");
            return;
        }

        while (true) {
            System.out.println("----- TEACHER PANEL -----");
            System.out.println("1. Add Question");
            System.out.println("2. View Questions");
            System.out.println("3. Logout");
            System.out.print("Choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> addQuestion();
                case 2 -> viewQuestions();
                case 3 -> { System.out.println("Logging out..."); return; }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    static void addQuestion() {
        try (Connection con = DBConnection.getConnection()) {
            System.out.print("Question: ");
            String q = sc.nextLine();
            System.out.print("Option A: ");
            String a = sc.nextLine();
            System.out.print("Option B: ");
            String b = sc.nextLine();
            System.out.print("Option C: ");
            String c = sc.nextLine();
            System.out.print("Option D: ");
            String d = sc.nextLine();
            System.out.print("Correct Option (A/B/C/D): ");
            String correct = sc.nextLine().toUpperCase();

            String sql = "INSERT INTO questions (question_text, option_a, option_b, option_c, option_d, correct_option) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, q);
            ps.setString(2, a);
            ps.setString(3, b);
            ps.setString(4, c);
            ps.setString(5, d);
            ps.setString(6, correct);
            ps.executeUpdate();
            System.out.println("Question added successfully!");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void viewQuestions() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT * FROM questions";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                System.out.println(rs.getInt("question_id") + ". " + rs.getString("question_text"));
                System.out.println("A: " + rs.getString("option_a"));
                System.out.println("B: " + rs.getString("option_b"));
                System.out.println("C: " + rs.getString("option_c"));
                System.out.println("D: " + rs.getString("option_d"));
                System.out.println("Correct: " + rs.getString("correct_option"));
                System.out.println("-----------------------------");
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= Student =================
    static void registerStudent() {
        try (Connection con = DBConnection.getConnection()) {
            System.out.print("Enter Name: ");
            String name = sc.nextLine();
            System.out.print("Enter Username: ");
            String username = sc.nextLine();
            System.out.print("Enter Password: ");
            String password = sc.nextLine();

            String sql = "INSERT INTO students (name, username, password) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.executeUpdate();
            System.out.println("Student registered successfully!");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static int loginStudent(String username, String password) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT student_id FROM students WHERE username=? AND password=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("student_id");
            return -1;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return -1;
        }
    }

    static void studentMenu() {
        System.out.print("Enter username: ");
        String username = sc.nextLine();
        System.out.print("Enter password: ");
        String password = sc.nextLine();

        int studentId = loginStudent(username, password);
        if (studentId == -1) {
            System.out.println("Login failed!");
            return;
        }

        System.out.println("----- QUIZ START -----");
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT * FROM questions";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            int score = 0;
            while (rs.next()) {
                System.out.println(rs.getString("question_text"));
                System.out.println("A: " + rs.getString("option_a"));
                System.out.println("B: " + rs.getString("option_b"));
                System.out.println("C: " + rs.getString("option_c"));
                System.out.println("D: " + rs.getString("option_d"));
                System.out.print("Your answer: ");
                String ans = sc.nextLine().toUpperCase();
                if (ans.equals(rs.getString("correct_option"))) {
                    score += 1;
                }
            }

            System.out.println("Quiz Finished! Your score: " + score);

            String insert = "INSERT INTO results (student_id, score) VALUES (?, ?)";
            PreparedStatement ps = con.prepareStatement(insert);
            ps.setInt(1, studentId);
            ps.setInt(2, score);
            ps.executeUpdate();
            System.out.println("Result saved!");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}