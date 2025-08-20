package projects.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import projects.exception.DbException;

public class DbConnection {
	private static String HOST = "localhost";
	private static String PASSWORD = "projects";
	private static int PORT = 3306;
	private static String SCHEMA = "projects";
	private static String USER = "projects";
	
	public static Connection getConnection() {
		String uri = String.format("jdbc:mysql://%s:%d/%s?user=%s&password=%s", HOST, PORT, SCHEMA, USER, PASSWORD);
		
		System.out.println("Attempting to connect to: " + SCHEMA);
		
		try {
			Connection conn = DriverManager.getConnection(uri);
			System.out.println("Successful Connection to: " + SCHEMA);
			return conn;
		} catch (SQLException e) {
			throw new DbException("Unable to connect to: " + SCHEMA);
		}
	}
}

