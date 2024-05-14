package it.polimi.tiw.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.polimi.tiw.beans.Album;

public class AlbumDAO {
	private Connection connection;
	
	public AlbumDAO(Connection connection) {
		this.connection = connection;
	}
	
	public List<Album> getAlbumsByUser(String username, Boolean ignoreUsername) throws SQLException{
		
		List<Album> albums = new ArrayList<>();
		String ignore = "";
		if(ignoreUsername) {
			ignore = "!";
		}
	
		String query = "SELECT idAlbum, title, user, date FROM Album WHERE user " + ignore +"= ? ORDER BY date DESC";
		
		ResultSet result = null;
		PreparedStatement pstatement = null;
		
		try {
			pstatement = connection.prepareStatement(query);
			System.out.println("arrivo qui");
			pstatement.setString(1, username);
			result = pstatement.executeQuery();
			System.out.println("arrivo qui2");
			while(result.next()) {
				Album album = new Album();
				album.setIdAlbum(result.getInt("idAlbum"));
				album.setTitle(result.getString("title"));
				album.setDate(result.getDate("date"));
				album.setUser(result.getString("user"));
				albums.add(album);
			}
		}catch (SQLException e){
			throw e;
		}finally {
			try {
				if(result != null) {
					result.close();
				}
			}catch (Exception e1) {
				throw e1;
			}
			try {
				if(pstatement != null) {
					pstatement.close();
				}
			}catch (Exception e2) {
				throw e2;
			}
		}	
		System.out.println(albums);
		return albums;
	}
	
	public int createAlbum(String albumTitle, String username) throws SQLException{
		String query = "INSERT into Album (title, user) VALUES (?, ?)";
		int rowsModified = 0;
		
		PreparedStatement pstatement = null;
		try {
			pstatement = connection.prepareStatement(query);
			pstatement.setString(1, albumTitle);
			pstatement.setString(2, username);
			rowsModified = pstatement.executeUpdate();
		}catch(SQLException e) {
			throw new SQLException(e);
		}finally {
			try {
				if (pstatement != null) {
					pstatement.close();
				}
			}catch (Exception e1){
				throw new SQLException(e1);
			}
		}
		return rowsModified;
	}
	
	public Album getAlbumByID(int idAlbum) throws SQLException {
        Album album = new Album();
        String query = "SELECT idAlbum, title, user FROM Album WHERE idAlbum = ?";
        ResultSet result = null;
        PreparedStatement pstatement = null;
        try {
            pstatement = connection.prepareStatement(query);
            pstatement.setInt(1, idAlbum);
            result = pstatement.executeQuery();
            if (result.next()) {
                album.setIdAlbum(idAlbum);
                album.setTitle(result.getString("title"));
                album.setUser(result.getString("user"));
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
        return album;
    }

	public String getUserOfAlbum(int idAlbum) throws SQLException {
		String query = "SELECT user FROM Album WHERE idAlbum = ?";
		String sol = null;
		ResultSet result = null;
        PreparedStatement pstatement = null;
        try {
            pstatement = connection.prepareStatement(query);
            pstatement.setInt(1, idAlbum);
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
}
