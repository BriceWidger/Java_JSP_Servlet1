import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.DriverPropertyInfo;
import java.sql.PreparedStatement;
import java.util.Properties;
import java.util.logging.Logger;

public class JavaBeanSecurityTest {
    public static void main(String[] args) throws Exception {
        final String[] captured = new String[4];
        final PreparedStatement statement = (PreparedStatement) Proxy.newProxyInstance(
            JavaBeanSecurityTest.class.getClassLoader(), new Class<?>[] { PreparedStatement.class },
            (proxy, method, values) -> {
                if (method.getName().equals("setString")) captured[(Integer) values[0]] = (String) values[1];
                if (method.getName().equals("executeUpdate")) return 1;
                return null;
            });
        final Connection connection = (Connection) Proxy.newProxyInstance(
            JavaBeanSecurityTest.class.getClassLoader(), new Class<?>[] { Connection.class },
            (proxy, method, values) -> {
                if (method.getName().equals("prepareStatement")) {
                    captured[0] = (String) values[0];
                    return statement;
                }
                return null;
            });
        DriverManager.registerDriver(new Driver() {
            public boolean acceptsURL(String url) { return url.startsWith("jdbc:oracle:"); }
            public Connection connect(String url, Properties info) { return acceptsURL(url) ? connection : null; }
            public int getMajorVersion() { return 1; }
            public int getMinorVersion() { return 0; }
            public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) { return new DriverPropertyInfo[0]; }
            public boolean jdbcCompliant() { return false; }
            public Logger getParentLogger() { return Logger.getGlobal(); }
        });
        JavaBean bean = new JavaBean();
        bean.setFname("x'); DROP TABLE CUSTOMER; --");
        bean.setLname("O'Brien");
        bean.setCountry("<script>alert(1)</script>");
        bean.add2DB();
        if (!"INSERT INTO CUSTOMER VALUES (?, ?, ?)".equals(captured[0])
            || !"x'); DROP TABLE CUSTOMER; --".equals(captured[1])
            || !"O'Brien".equals(captured[2])
            || !"<script>alert(1)</script>".equals(captured[3])) {
            throw new AssertionError("Input was not bound as literal parameters");
        }
        System.out.println("Prepared statement binds all three inputs as literals");
    }
}
