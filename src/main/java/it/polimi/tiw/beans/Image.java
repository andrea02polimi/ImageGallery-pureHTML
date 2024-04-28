package it.polimi.tiw.beans;
import java.util.Date;

public class Image {
	private int idImage;
	private String user;
	private String title;
	private Date date;
	private String description;
	private String path;
	
	public void setIdImage(int idImage) {
		this.idImage = idImage;
	}
	
	public int getIdImage() {
		return idImage;
	}
	
	public void setUser(String user) {
		this.user = user;
	}
	
	public String getUser() {
		return user;
	}
	
	public void setTitle(String title) {
		this.title = title;
	}
	
	public String getTitle() {
		return title;
	}
	
	public void setDate(Date date) {
		this.date = date;
	}
	
	public Date getDate() {
		return date;
	}
	
	public void setDescription(String description) {
		this.description = description;
	}
	
	public String getDescription() {
		return description;
	}
	
	public void setPath(String path) {
		this.path = path;
	}
	
	public String getPath() {
		return path;
	}
}
