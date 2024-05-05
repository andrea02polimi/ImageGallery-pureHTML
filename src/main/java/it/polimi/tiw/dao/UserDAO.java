package it.polimi.tiw.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.polimi.tiw.beans.User;

public class UserDAO {
	private Connection connection;
	
	public UserDAO(Connection connection) {
		this.connection = connection;
	}
	
	public User checkCredentials(String username, String password) throws SQLException{
		String query = "SELECT username, email, password FROM User WHERE username = ? AND password =?";
		try (PreparedStatement pstatement = connection.prepareStatement(query);) {
            pstatement.setString(1, username);
            pstatement.setString(2, password);
            
            System.out.println(username);
            System.out.println(password);
            
            try (ResultSet result = pstatement.executeQuery();) {
            	
            	System.out.println("ciaoiaociaociao");
            	
                if (!result.isBeforeFirst()) // no results, credential check failed
                    return null;
                else {
                    result.next();
                    User user = new User();
                    user.setUsername(result.getString("username"));
                    user.setEmail(result.getString("email"));
                    user.setPassword(result.getString("password"));
                    return user;
                }
            }
        }
	}
	
	public int checkByUsername(String username) throws SQLException{
		String query = "SELECT * FROM User WHERE username = ?";
		try (PreparedStatement pstatement = connection.prepareStatement(query);) {
            pstatement.setString(1, username);
            try (ResultSet result = pstatement.executeQuery();) {
                if (!result.isBeforeFirst()) // no results
                    return -1;
                else {
                    return 0;
                }
            }
        }
	}
	
	public void registerUser(String username, String email, String password) throws SQLException{

		String query = "INSERT INTO User ("
			    + " username,"
			    + " email,"
			    + " password,"
			    + " ) VALUES ("
			    + "?, ?, ?)";
		
		try (PreparedStatement pstatement = connection.prepareStatement(query);) {
			pstatement.setString(1, username);
			pstatement.setString(2, email);
			pstatement.setString(3, password);

		    pstatement.executeUpdate();
		    pstatement.close();
        }
	}
}
