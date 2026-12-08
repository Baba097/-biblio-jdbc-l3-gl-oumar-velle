package sn.isi.biblio.config;

import java.io.InputStream;
import java.util.Properties;


public final class ReadProperties {
    private static final Properties properties = new Properties();

    static {
        try {
            InputStream input = ReadProperties.class
                    .getClassLoader()
                    .getResourceAsStream("db.properties");

            if (input == null) {
                throw new RuntimeException("Impossible de trouver db.properties");
            }

            properties.load(input);
            input.close();

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du chargement de la configuration", e);
        }
    }

    public static String get(String key) {
        return properties.getProperty(key);
    }
}
