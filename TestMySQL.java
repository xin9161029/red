import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TestMySQL {
    public static void main(String[] args) {
        String[] passwords = {"", "root", "123456", "admin"};
        String url = "jdbc:mysql://localhost:3306/red?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false";
        String user = "root";
        
        for (String pwd : passwords) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                Connection conn = DriverManager.getConnection(url, user, pwd);
                System.out.println("密码 '" + pwd + "' 连接成功!");
                conn.close();
                break;
            } catch (ClassNotFoundException e) {
                System.out.println("驱动加载失败");
            } catch (SQLException e) {
                System.out.println("密码 '" + pwd + "' 连接失败: " + e.getMessage());
            }
        }
    }
}