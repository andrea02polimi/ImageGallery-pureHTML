package it.polimi.tiw.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import it.polimi.tiw.beans.Image;
import it.polimi.tiw.beans.Comment;

public class ImageDAO {
	private Connection connection;

	public ImageDAO(Connection connection) {
		this.connection = connection;
	}
	
	public Image getImge(int idImage) throws SQLException{
		String query = "SELECT * FROM Image WHERE idImage = ? "; // id image scritto cosi??
		try (PreparedStatement pstatement = connection.prepareStatement(query);) {
            pstatement.setLong(1, idImage);
            try (ResultSet result = pstatement.executeQuery();) {
                if (!result.isBeforeFirst())
                    return null;
                else {
                    result.next();
                    Image image = new Image();
                    image.setIdImage(result.getInt("idImage"));
                    image.setPath(result.getString("path")); // nome degli attributi?
                    image.setUser(result.getString("user"));
                    image.setTitle(result.getString("title"));
                    //image.setDate(new Date(result.getString("date"))); da sistemare
                    image.setDescription(result.getString("description"));
                    return image;
                }
            }
        }
	}
	
	public List<Comment> getComments(int idImage) throws SQLException{
		String query = "SELECT * FROM Comment WHERE idImage = ?";
		List<Comment> commentsList = new ArrayList<Comment>();
		
		try (PreparedStatement pstatement = connection.prepareStatement(query);) {
            pstatement.setLong(1, idImage);
            try (ResultSet result = pstatement.executeQuery();) {
                if (!result.isBeforeFirst()) // no results, credential check failed
                    return null;
                else {
                	
                	while ( result.next() ) {
                		Comment comment = new Comment();
                		
                		comment.setIdComment(result.getInt("id")); // nome attributi?
                		comment.setIdImage(result.getInt("idImage"));
                		comment.setText(result.getString("text"));
                		comment.setUser(result.getString("user"));
                		commentsList.add(comment);
                    }
                	return commentsList;
                }
            }
        }
	}
	
	public int deleteImage(int idImage) throws SQLException{
		String query = "DELETE FROM Image WHERE idImage = ?"; // da fare la query
		
		try (PreparedStatement pstatement = connection.prepareStatement(query);) {
            pstatement.setLong(1, idImage);
            try (ResultSet result = pstatement.executeQuery();) {
                if (!result.isBeforeFirst()) // no results, credential check failed
                    return -1;  // ha senso?
                else {
                	return 0;
                }
            }
        }
	}
}
