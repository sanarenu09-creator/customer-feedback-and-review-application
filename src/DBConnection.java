import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/connection"; // your DB name
    private static final String USER = "root";  // your MySQL username
    private static final String PASSWORD = "Sana224100"; // your MySQL password

    static {
        try {
            // Ensure the MySQL driver class is loaded. With JDBC 4+ this is usually automatic
            // when the connector JAR is on the runtime classpath, but this makes failures clearer.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found. Make sure mysql-connector JAR is on the classpath.");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
