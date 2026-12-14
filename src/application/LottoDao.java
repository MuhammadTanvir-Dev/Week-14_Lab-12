package application;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class LottoDao {

    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DB_CONNECTION = "jdbc:mysql://localhost:3306/lotto_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Mysql123@";

    private LottoDao() {}

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DB_DRIVER);
        } catch (ClassNotFoundException exception) {
            throw new SQLException("MySQL Driver not found.", exception);
        }
        return DriverManager.getConnection(DB_CONNECTION, DB_USER, DB_PASSWORD);
    }

    public static synchronized void saveRun(int runId, int min, int max, int qty, String numbers) throws SQLException {
        String sql = "INSERT INTO lotto_results (run_number, min_num, max_num, ball_quantity, lotto_numbers) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, runId);
            pstmt.setInt(2, min);
            pstmt.setInt(3, max);
            pstmt.setInt(4, qty);
            pstmt.setString(5, numbers);
            pstmt.executeUpdate();
        }
    }
}
