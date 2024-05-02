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
	
		String query = "SELECT idAlbum, albumTitle, user, date FROM Album WHERE user " + ignore +"= ? ORDER BY date DESC";
		
		ResultSet result = null;
		PreparedStatement pstatement = null;
		
		try {
			pstatement = connection.prepareStatement(query);
			pstatement.setString(1, username);
			result = pstatement.executeQuery();
				while(result.next()) {
					Album album = new Album();
					album.setIdAlbum(result.getInt("idAlbum"));
					album.setAlbumTitle(result.getString("albumTitle"));
					album.setDate(result.getDate("date"));
					album.setUser(result.getString("user"));
					albums.add(album);
				}
		}catch (SQLException e){
			throw new SQLException(e);
		}finally {
			try {
				if(result != null) {
					result.close();
				}
			}catch (Exception e1) {
				throw new SQLException(e1);
			}
			try {
				if(pstatement != null) {
					pstatement.close();
				}
			}catch (Exception e2) {
				throw new SQLException(e2);
			}
		}	
		return albums;
	}
	
	public int createAlbum(String albumTitle, String username) throws SQLException{
		String query = "INSERT into Album (albumTitle, user) VALUES (?, ?)";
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
}
