import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class DeleteTestAccount {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:mysql://localhost:3306/ledger_db?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&useSSL=false";
        try (Connection conn = DriverManager.getConnection(url, "root", "<your-password>")) {
            long userId;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT id FROM sys_user WHERE username = ?")) {
                ps.setString(1, "testcsq01");
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("deleted=0 (testcsq01 not found)");
                        return;
                    }
                    userId = rs.getLong(1);
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM acc_account WHERE user_id = ? AND name LIKE ?")) {
                ps.setLong(1, userId);
                ps.setString(2, "自动化测试科目%");
                int deleted = ps.executeUpdate();
                System.out.println("deleted=" + deleted);
            }
        }
    }
}
