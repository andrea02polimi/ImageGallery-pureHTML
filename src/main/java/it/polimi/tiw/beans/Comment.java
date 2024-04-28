package it.polimi.tiw.beans;

public class Comment {
	private int idComment;
	private int idImage;
	private String text;
	private String user;
	
	public void setIdComment(int idComment) {
		this.idComment = idComment;
	}
	
	public int getIdComment() {
		return idComment;
	}
	
	public void setIdImage(int idImage) {
		this.idImage = idImage;
	}
	
	public int getIdImage() {
		return idImage;
	}
	
	public void setText(String text) {
		this.text = text;
	}
	
	public String getText() {
		return text;
	}
	
	public void setUser(String user) {
		this.user = user;
	}
	
	public String getUser() {
		return user;
	}
}
