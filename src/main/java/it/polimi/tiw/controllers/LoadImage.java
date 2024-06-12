package it.polimi.tiw.controllers;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.SQLException;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringEscapeUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ServletContextTemplateResolver;

import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.ImageDAO;
import it.polimi.tiw.utils.ConnectionHandler;
import it.polimi.tiw.utils.Security;

@WebServlet("/LoadImage")
@MultipartConfig
public class LoadImage extends HttpServlet{
	
	private static final long serialVersionUID = 1L;
	
	private Connection connection = null;
	private TemplateEngine templateEngine;
	
	private String folderPath = "";
	
	public LoadImage() {
		super();
	}
	
	public void init() throws ServletException {
		
		folderPath = getServletContext().getInitParameter("uploadPath");
		
		connection = ConnectionHandler.getConnection(getServletContext());
		ServletContext servletContext = getServletContext();
		ServletContextTemplateResolver templateResolver = new ServletContextTemplateResolver(servletContext);
		templateResolver.setTemplateMode(TemplateMode.HTML);
		this.templateEngine = new TemplateEngine();
		this.templateEngine.setTemplateResolver(templateResolver);
		templateResolver.setSuffix(".html");
	}
	
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession();
		if (session.isNew() || session.getAttribute("user") == null) {
			String loginpath = getServletContext().getContextPath() + "/index.html";
			response.sendRedirect(loginpath);
			return;
		}
		
		String errorMsgCode = "";
		boolean badRequest = false;
		
		String username = null;
		String title = null;
		String description = null;
		String imagePath = null;
		
		User user = (User) session.getAttribute("user");
		username = user.getUsername();
		title = StringEscapeUtils.escapeJava(request.getParameter("imageTitle"));
		description = StringEscapeUtils.escapeJava(request.getParameter("imageDescription"));

		Part filePart = request.getPart("imageFile");

		// We first check the parameter needed is present
		System.out.println("title: " + title);
		System.out.println("description: " + description);
		System.out.println("file: " + filePart);
		if(title == null || title.isEmpty()) {
			errorMsgCode = errorMsgCode + "2";
			System.out.println("titolo vuoto");
			badRequest = true;
		}
		else {
			ImageDAO imageDAO = new ImageDAO(connection);
			try {
				if (imageDAO.titleUsed(username, title)) {
					errorMsgCode = errorMsgCode + "4";
					badRequest = true;
				}
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		if(description == null || description.isEmpty()) {
			errorMsgCode = errorMsgCode + "7";
			System.out.println("desc vuota");
			badRequest = true;
		}
		if (filePart == null || filePart.getSize() <= 0) {
			errorMsgCode = errorMsgCode + "3";
			System.out.println("no file");
			badRequest = true;
		}
		else{
			String contentType = filePart.getContentType();
			System.out.println("Type " + contentType);
			if (!contentType.startsWith("image")) {
				errorMsgCode = errorMsgCode + "5";
				badRequest = true;
			}
			else {
				String fileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
				System.out.println("Input Filename: " + fileName);

				imagePath = folderPath + fileName;

				File file = new File(imagePath);
				
				String newPath = null;

				InputStream fileContent = filePart.getInputStream();
				byte[] hash = null;
				try {
					Files.copy(fileContent, file.toPath());
					byte[] data = Files.readAllBytes(Paths.get(imagePath));
					hash = MessageDigest.getInstance("SHA-256").digest(data);
					String checksum = new BigInteger(1, hash).toString(16);
					String newname = (Security.hashPassword(checksum + title + username + description)).replace("/", "").replace("\\", "").replace("+", "").replace("=", "");
					newPath = folderPath + newname + "." + FilenameUtils.getExtension(fileName);
					File destination = new File(newPath);
					file.renameTo(destination);
					
					ImageDAO imageDAO = new ImageDAO(connection);
					imageDAO.uploadImage(username, title, description, newPath);
					System.out.println("File saved correctly!");
				}
				catch (java.nio.file.FileAlreadyExistsException e) {
					errorMsgCode = errorMsgCode + "6";
					badRequest = true;
				}
				catch (NoSuchAlgorithmException e) {
					response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Hash error");
					System.out.println("Hash error");
					e.printStackTrace();
				}
				catch (SQLException e) {
					response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "DB error");
					System.out.println("Error in upload Image (DAO)");
					e.printStackTrace();
				}				
			}
		}
		
		String ctxpath = getServletContext().getContextPath();
		if (badRequest) {
			response.sendRedirect(ctxpath + "/HomeRedirect?emc=" + errorMsgCode);
		}else {
			response.sendRedirect(ctxpath + "/HomeRedirect");
		}
	}
	
	public void destroy() {
		try {
			ConnectionHandler.closeConnection(connection);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
