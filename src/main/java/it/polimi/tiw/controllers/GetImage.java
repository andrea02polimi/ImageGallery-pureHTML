package it.polimi.tiw.controllers;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/GetImage")
public class GetImage extends HttpServlet{
	private static final long serialVersionUID = 1L;

	String folderPath = "";

	public void init() throws ServletException {
		folderPath = getServletContext().getInitParameter("uploadPath");
	}
	
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String imagePath = request.getParameter("imagePath");
		System.out.println(imagePath);
		
		File file = new File(imagePath);
																									
		// copy file to output stream
		Files.copy(file.toPath(), response.getOutputStream());
	}
}
