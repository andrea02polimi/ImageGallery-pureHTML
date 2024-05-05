package it.polimi.tiw.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.polimi.tiw.beans.Image;

public class ImageDAO {
	private Connection connection;

	public ImageDAO(Connection connection) {
		this.connection = connection;
	}
	
	public Image getImage(int idImage) throws SQLException{
		String query = "SELECT * FROM Image WHERE idImage = ? ";
		try (PreparedStatement pstatement = connection.prepareStatement(query);) {
            pstatement.setLong(1, idImage);
            try (ResultSet result = pstatement.executeQuery();) {
                if (!result.isBeforeFirst())
                    return null;
                else {
                    result.next();
                    Image image = new Image();
                    image.setIdImage(result.getInt("idImage"));
                    image.setPath(result.getString("path")); 
                    image.setUser(result.getString("user"));
                    image.setTitle(result.getString("title"));
                    image.setDescription(result.getString("description"));
                    return image;
                }
            }
        }
	}
	
	public void deleteImage(int idImage) throws SQLException{
		String query = "DELETE FROM Image WHERE idImage = ?";
		
		try (PreparedStatement pstatement = connection.prepareStatement(query);) {
            pstatement.setInt(1, idImage);
            pstatement.executeUpdate();
        }
	}
	
	public int uploadImage(String user, String title, String description, String path) throws SQLException{
		String query = "INSERT into Image (user, title, description, path) VALUES(?, ?, ?, ?)";
        int rowsModified = 0;
        PreparedStatement pstatement = null;
        try {
            pstatement = connection.prepareStatement(query);
            pstatement.setString(1, user);
            pstatement.setString(2, title);
            pstatement.setString(3, description);
            pstatement.setString(4, path);
            rowsModified = pstatement.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            try {
                if (pstatement != null) {
                    pstatement.close();
                }
            } catch (Exception e1) {
                throw e1;
            }
        }
        return rowsModified;
	}
}
