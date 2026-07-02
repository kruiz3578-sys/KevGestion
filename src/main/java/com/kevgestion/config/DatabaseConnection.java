package com.kevgestion.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnection - Patron SINGLETON
 *
 * Garantiza que exista una unica forma de obtener la conexion a la base
 * de datos SQL Server en toda la aplicacion. Aqui es donde debes cambiar
 * los datos de tu servidor (host, puerto, nombre de BD, usuario, clave).
 *
 * En un Servlet o DAO se usa asi:
 *      Connection con = DatabaseConnection.getInstance().getConnection();
 */
public class DatabaseConnection {

    // ---------------------------------------------------------------
    //  CONFIGURA AQUI TUS DATOS DE SQL SERVER MANAGEMENT STUDIO 19
    // ---------------------------------------------------------------
    private static final String SERVER   = "localhost";      // nombre o IP del servidor
    private static final String PORT     = "1433";           // puerto por defecto de SQL Server
    private static final String DATABASE = "KevGestionDB";   // nombre de la base de datos
    private static final String USER     = "sa";              // usuario de SQL Server
    private static final String PASSWORD = "KevGestion2026"; // clave de SQL Server

    private static final String URL =
            "jdbc:sqlserver://" + SERVER + ":" + PORT + ";"
            + "databaseName=" + DATABASE + ";"
            + "encrypt=true;trustServerCertificate=true;loginTimeout=30;";

    // Unica instancia de la clase (Singleton)
    private static DatabaseConnection instance;

    // Constructor privado: nadie fuera de esta clase puede hacer "new DatabaseConnection()"
    private DatabaseConnection() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("No se encontro el driver de SQL Server. "
                    + "Verifica la dependencia mssql-jdbc en el pom.xml", e);
        }
    }

    /**
     * Punto de acceso global al Singleton.
     * Si aun no existe la instancia, la crea. Si ya existe, la reutiliza.
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Devuelve una conexion abierta lista para usar.
     * Se crea una nueva conexion fisica cada vez que se llama, pero el
     * objeto DatabaseConnection (el Singleton) sigue siendo uno solo.
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
