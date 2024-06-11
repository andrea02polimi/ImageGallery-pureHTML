package it.polimi.tiw.controllers;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang.StringEscapeUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ServletContextTemplateResolver;

import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.AlbumDAO;
import it.polimi.tiw.dao.UserDAO;
import it.polimi.tiw.utils.ConnectionHandler;

@WebServlet("/CreateAlbum")
public class CreateAlbum extends HttpServlet{

	private static final long serialVersionUID = 1L;
	
	private Connection connection = null;
	private TemplateEngine templateEngine;
	
	public CreateAlbum() {
		super();
	}
	
	public void init() throws ServletException {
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
		String errorMessage = "";
		boolean invalidInput = false;
		String errorMessageCode = "";
	
		String username = null;
		String albumTitle = null;
		
		User user = (User) session.getAttribute("user");
		username = user.getUsername();
		albumTitle = StringEscapeUtils.escapeJava(request.getParameter("albumTitle"));
		
		System.out.println(username);
		System.out.println(albumTitle);
		
		UserDAO userDAO = new UserDAO(connection);
		AlbumDAO albumDAO = new AlbumDAO(connection);
		
		try {
			if (userDAO.checkByUsername(username) != 0) {
				errorMessage = errorMessage + "Invalid Username";
				invalidInput = true;
			}
			if (albumTitle == null || albumTitle.isEmpty()) {
				errorMessage = errorMessage + "Album title cannot be empty";
				invalidInput = true;
			}
			
		}catch(SQLException e) {
			e.printStackTrace();
			return;
		}
		
		
		try {
			if (!invalidInput) {
				albumDAO.createAlbum(albumTitle, username);
			}
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error Creating Album");
		}
		
		/*
		ServletContext servletContext = getServletContext();
		final WebContext ctx = new WebContext(request, response, servletContext, request.getLocale());
		if (missingCredentials) {
			ctx.setVariable("errorMsgLogin", "Missing credentials");
		}
		else{
			ctx.setVariable("errorMsgLogin", "Incorrect username or password");
		}
		path = "/index.html";
		templateEngine.process(path, ctx, response.getWriter());
		*/
		
		ServletContext servletContext = getServletContext();	
		String ctxpath = servletContext.getContextPath();
		String path = ctxpath + "/HomeRedirect";
		if (invalidInput) {
			path = path + "?emc=1";
			//final WebContext ctx = new WebContext(request, response, servletContext, request.getLocale());
			//ctx.setVariable("errorMsg", errorMessage);
			//templateEngine.process("/WEB-INF/home.html", ctx, response.getWriter());
		} else {
			response.sendRedirect(path);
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
