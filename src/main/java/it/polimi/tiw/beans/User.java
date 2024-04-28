package it.polimi.tiw.beans;

public class User {
	String username;
	//String password;
	String email;
	
	public void setUsername(String name) {
		username = name;
	}
	
	public String getUsername() {
		return username;
	}

	public void setEmail(String email) {
		this.email = email;
	}
	
	public String getEmail() {
		return email;
	}

}
