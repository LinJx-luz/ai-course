import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.nio.file.Files;
import java.nio.file.Paths;

public class UpdateDb {
    public static void main(String[] args) throws Exception {
        String intro = new String(Files.readAllBytes(Paths.get("d:/aicourse1/database/intro.txt")), "UTF-8");
        String evaluation = new String(Files.readAllBytes(Paths.get("d:/aicourse1/database/evaluation.txt")), "UTF-8");

        String url = "jdbc:mysql://localhost:3306/ai_course_system?useUnicode=true&characterEncoding=UTF-8&useSSL=false";
        Connection conn = DriverManager.getConnection(url, "root", "123456");

        String sql1 = "UPDATE kg_knowledge_point SET introduction = ? WHERE id = 7";
        PreparedStatement ps1 = conn.prepareStatement(sql1);
        ps1.setString(1, intro);
        ps1.executeUpdate();

        String sql2 = "UPDATE kg_knowledge_point SET evaluation = ? WHERE id = 7";
        PreparedStatement ps2 = conn.prepareStatement(sql2);
        ps2.setString(1, evaluation);
        ps2.executeUpdate();

        System.out.println("Updated successfully");

        ps1.close();
        ps2.close();
        conn.close();
    }
}
