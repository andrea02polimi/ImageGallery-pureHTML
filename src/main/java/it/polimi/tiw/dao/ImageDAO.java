package it.polimi.tiw.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
			catch (SQLException e){
				throw e;
			}
		}
		catch (SQLException e2){
			throw e2;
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
	
	public List<Image> getImagesByUsername(String username) throws SQLException{
		
		List<Image> images = new ArrayList<>();
		
		String query = "SELECT * FROM Image WHERE user = ? ";
		
		try (PreparedStatement pstatement = connection.prepareStatement(query);) {
            pstatement.setString(1, username);
            try (ResultSet result = pstatement.executeQuery();) {
                if (!result.isBeforeFirst())
                    return null;
                else {
                	
                    while(result.next()) {
                    	Image image = new Image();
                        image.setIdImage(result.getInt("idImage"));
                        image.setPath(result.getString("path")); 
                        image.setUser(result.getString("user"));
                        image.setTitle(result.getString("title"));
                        image.setDescription(result.getString("description"));
                        images.add(image);
                    }
                    
                    return images;
                }
            }
        }
	}

	public String getUserOfImage(int idImage) throws SQLException {
		String query = "SELECT user FROM Image WHERE idImage = ?";
		String sol = null;
		ResultSet result = null;
        PreparedStatement pstatement = null;
        try {
            pstatement = connection.prepareStatement(query);
            pstatement.setInt(1, idImage);
            result = pstatement.executeQuery();
            if (result.next()) {
                sol = result.getString("user"); 
            }
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            try {
                if (result != null) {
                    result.close();
                }
            } catch (Exception e1) {
                throw new SQLException(e1);
            }
            try {
                if (pstatement != null) {
                    pstatement.close();
                }
            } catch (Exception e2) {
                throw new SQLException(e2);
            }
        }
		return sol;
	}
	
	public String getImagePath(String idImage) throws SQLException {
		String query = "SELECT path FROM Image WHERE idImage = ?";
		String sol = null;
		ResultSet result = null;
        PreparedStatement pstatement = null;
        try {
            pstatement = connection.prepareStatement(query);
            pstatement.setString(1, idImage);
            result = pstatement.executeQuery();
            if (result.next()) {
                sol = result.getString("path"); 
            }
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            try {
                if (result != null) {
                    result.close();
                }
            } catch (Exception e1) {
                throw new SQLException(e1);
            }
            try {
                if (pstatement != null) {
                    pstatement.close();
                }
            } catch (Exception e2) {
                throw new SQLException(e2);
            }
        }
		return sol;
	}
	
	public Boolean titleUsed(String Username, String ImageTitle) throws SQLException {
		String query = "SELECT idImage FROM Image WHERE user = ? AND title = ?";
		Boolean ImageExists = false;
		ResultSet result = null;
        PreparedStatement pstatement = null;
        try {
            pstatement = connection.prepareStatement(query);
            pstatement.setString(1, Username);
            pstatement.setString(2, ImageTitle);
            result = pstatement.executeQuery();
            if (result.next()) {
                ImageExists = true;
            }
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            try {
                if (result != null) {
                    result.close();
                }
            } catch (Exception e1) {
                throw new SQLException(e1);
            }
            try {
                if (pstatement != null) {
                    pstatement.close();
                }
            } catch (Exception e2) {
                throw new SQLException(e2);
            }
        }
		return ImageExists;
	}
	
	public List<Image> getSortedImagesList(int idAlbum) throws SQLException{
		String query = "SELECT I.idImage, user, title, date, description, path FROM Image I JOIN Cell C ON I.idImage = C.idImage WHERE idAlbum = ? ORDER BY date DESC";
		List<Image> sol = new ArrayList<>();
		ResultSet result = null;
        PreparedStatement pstatement = null;
        try {
        	pstatement = connection.prepareStatement(query);
        	pstatement.setInt(1, idAlbum);
			result = pstatement.executeQuery();
        	while(result.next()) {
				Image image = new Image();
				image.setDate(result.getDate("date"));
				image.setDescription(result.getString("description"));
				image.setIdImage(result.getInt("idImage"));
				image.setPath(result.getString("path"));
				image.setTitle(result.getString("title"));
				image.setUser(result.getString("user"));
				sol.add(image);
			}
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            try {
                if (result != null) {
                    result.close();
                }
            } catch (Exception e1) {
                throw new SQLException(e1);
            }
            try {
                if (pstatement != null) {
                    pstatement.close();
                }
            } catch (Exception e2) {
                throw new SQLException(e2);
            }
        }
		return sol;
	}
}
