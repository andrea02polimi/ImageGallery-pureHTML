package it.polimi.tiw.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.polimi.tiw.beans.Comment;

public class CommentDAO {
	private Connection connection;
	
	public CommentDAO(Connection connection) {
		this.connection = connection;
	}
	
	public int createComment(String author, String content, int idImage) throws SQLException{
		String query = "INSERT into Comment (idImage, text, user) VALUES (?, ?, ?)";
		int rowsModified = 0;
		
		PreparedStatement pstatement = null;
		try {
			pstatement = connection.prepareStatement(query);
			pstatement.setInt(1, idImage);
			pstatement.setString(2, content);
			pstatement.setString(3, author);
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
	
	public List<Comment> getCommentsByImage(int idImage) throws SQLException{
		List<Comment> comments = new ArrayList<Comment>();
		String query = "SELECT text, user FROM Comment WHERE idImage = ? ORDER BY idComment DESC";
		
		ResultSet result = null;
		PreparedStatement pstatement = null;
		
		try {
			pstatement = connection.prepareStatement(query);
			pstatement.setInt(1, idImage);
			result = pstatement.executeQuery();
				while(result.next()) {
					Comment comment = new Comment();
					comment.setText(result.getString("text"));
					comment.setUser(result.getString("user"));
					comments.add(comment);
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
		return comments;
	}
}
