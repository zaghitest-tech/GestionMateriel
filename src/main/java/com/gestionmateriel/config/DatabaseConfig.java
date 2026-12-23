package com.gestionmateriel.config;

import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {

    private static final Properties properties = new Properties();

    static {
        try (InputStream input = DatabaseConfig.class.getClassLoader()
                .getResourceAsStream("database.properties")) {
            if (input == null) {
                throw new RuntimeException("Fichier database.properties introuvable !");
            }
            properties.load(input);
        } catch (Exception e) {
            throw new RuntimeException("Erreur chargement configuration", e);
        }
    }

    public static String getUrl()      { return properties.getProperty("db.url"); }
    public static String getUsername() { return properties.getProperty("db.username"); }
    public static String getPassword() { return properties.getProperty("db.password"); }
}