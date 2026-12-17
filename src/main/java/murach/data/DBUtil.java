package murach.data;

import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class DBUtil {

    private static final EntityManagerFactory emf = createEmf();

    private static EntityManagerFactory createEmf() {
        Map<String, String> props = new HashMap<>();
        String url = System.getProperty("db.url");
        String user = System.getProperty("db.user");
        String pass = System.getProperty("db.pass");
        if (url != null) {
            props.put("jakarta.persistence.jdbc.url", url);
        }
        if (user != null) {
            props.put("jakarta.persistence.jdbc.user", user);
        }
        if (pass != null) {
            props.put("jakarta.persistence.jdbc.password", pass);
        }
        return Persistence.createEntityManagerFactory("emailListPU", props);
    }

    public static EntityManagerFactory getEmFactory() {
        return emf;
    }
}
