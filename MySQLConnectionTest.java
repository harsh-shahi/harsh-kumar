import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySQLConnectionTest {
    public static void main(String[] args) {
        String url = System.getenv().getOrDefault(
                "DB_URL",
                "jdbc:mysql://localhost:3306/volunteer_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
        );
        String username = System.getenv().getOrDefault("DB_USERNAME", "root");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection connection = DriverManager.getConnection(url, username, password);
            
            if (connection != null) {
                System.out.println("✅ SUCCESS: MySQL Connection Successful!");
                System.out.println("Database: volunteer_db");
                System.out.println("Username: " + username);
                connection.close();
            }
        } catch (ClassNotFoundException e) {
            System.out.println("❌ ERROR: MySQL JDBC Driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("❌ ERROR: Failed to connect to MySQL!");
            System.out.println("Details: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
