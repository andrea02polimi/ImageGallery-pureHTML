package it.polimi.tiw.controllers;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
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
		if (filePart == null || filePart.getSize() <= 0) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing file in request!");
			return;
		}

		// We then check the parameter is valid (in this case right format)
		String contentType = filePart.getContentType();
		System.out.println("Type " + contentType);

		if (!contentType.startsWith("image")) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "File format not permitted");
			return;
		}

		String fileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
		System.out.println("Filename: " + fileName);

		imagePath = folderPath + fileName;
		System.out.println("Output path: " + imagePath);

		File file = new File(imagePath);
		
		String newPath = null;

		try (InputStream fileContent = filePart.getInputStream()) {
			// TODO: WHAT HAPPENS IF A FILE WITH THE SAME NAME ALREADY EXISTS?
			
			Files.copy(fileContent, file.toPath());

			byte[] data = Files.readAllBytes(Paths.get(imagePath));

			byte[] hash = MessageDigest.getInstance("SHA-256").digest(data);

			String checksum = new BigInteger(1, hash).toString(16);

			String newname = (Security.hashPassword(checksum + title + username + description)).replace("/", "-").replace("\\", "_");
			
			newPath = folderPath + newname + "." + FilenameUtils.getExtension(fileName);

			File destination = new File(newPath);

			file.renameTo(destination);
			//Files.copy(fileContent, file.toPath());
			System.out.println("File saved correctly!");

		} catch (Exception e) {
			e.printStackTrace();
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error while saving file");
		}
		
		ImageDAO imageDAO = new ImageDAO(connection);
		
		try {
			imageDAO.uploadImage(username, title, description, newPath);
		} catch(SQLException e) {
			e.printStackTrace();
			return;
		}
		
		String ctxpath = getServletContext().getContextPath();
		response.sendRedirect(ctxpath + "/HomeRedirect");
	}
	
	public void destroy() {
		try {
			ConnectionHandler.closeConnection(connection);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
