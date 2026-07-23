import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class TestHikari {
    public static void main(String[] args) {
        try {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl("jdbc:mysql://localhost:3306/mysql?sslMode=DISABLED&allowPublicKeyRetrieval=true");
            config.setUsername("root");
            config.setPassword("root");
            config.addDataSourceProperty("trustCertificateKeyStoreUrl", "");
            config.addDataSourceProperty("trustCertificateKeyStorePassword", "");
            
            HikariDataSource ds = new HikariDataSource(config);
            System.out.println("Hikari initialized successfully!");
            ds.close();
        } catch (Exception e) {
            System.out.println("Hikari connection failed: " + e.getMessage());
        }
    }
}
