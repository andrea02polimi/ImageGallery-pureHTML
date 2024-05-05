package it.polimi.tiw.beans;

import java.util.Date;

public class Album {
	private int idAlbum;
	private String title;
	private String user;
	private Date date;
	
	public void setIdAlbum(int idAlbum) {
		this.idAlbum = idAlbum;
	}
	
	public int getIdAlbum() {
		return idAlbum;
	}
	
	public void setTitle(String albumTitle) {
		this.title = albumTitle;
	}
	
	public String getTitle() {
		return title;
	}
	
	
	public void setUser(String user) {
		this.user = user;
	}
	
	public String getUser() {
		return user;
	}
	
	public void setDate(Date date) {
		this.date = date;
	}
	
	public Date getDate() {
		return date;
	}
}
