package it.polimi.tiw.controllers;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ServletContextTemplateResolver;

import it.polimi.tiw.beans.Album;
import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.AlbumDAO;
import it.polimi.tiw.utils.ConnectionHandler;

@WebServlet("/HomeRedirect")
public class HomeRedirect extends HttpServlet{
	
	private static final long serialVersionUID = 1L;
	
	private Connection connection = null;
	private TemplateEngine templateEngine;

	public HomeRedirect() {
		super();
	}

	public void init() throws ServletException {
		ServletContext servletContext = getServletContext();
		ServletContextTemplateResolver templateResolver = new ServletContextTemplateResolver(servletContext);
		templateResolver.setTemplateMode(TemplateMode.HTML);
		this.templateEngine = new TemplateEngine();
		this.templateEngine.setTemplateResolver(templateResolver);
		templateResolver.setSuffix(".html");
		connection = ConnectionHandler.getConnection(getServletContext());
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// If the user is not logged in (not present in session) redirect to the login
		String loginpath = getServletContext().getContextPath() + "/index.html";
		HttpSession s = request.getSession();
		if (s.isNew() || s.getAttribute("user") == null) {
			response.sendRedirect(loginpath);
			return;
		} 
		User u = (User) s.getAttribute("user");
		String errorMessageCode = request.getParameter("emc");
		
		AlbumDAO albumDAO = new AlbumDAO(connection);
		List<Album> my_albums = null;
		List<Album> other_albums = null;
		
		try {
			my_albums = albumDAO.getAlbumsByUser(u.getUsername(), false);
			other_albums = albumDAO.getAlbumsByUser(u.getUsername(), true);
		}catch(SQLException e) {
			System.out.println("erroreeeeeeeeeeee");
			System.out.println(e);
		}
		//UserDAO uDao = new UserDAO(connection);
		//List<ProjectStats> projects = null;
		//try {
			//projects = wDao.findProjects();
		//} catch (SQLException e) {
			// throw new ServletException(e);
			//response.sendError(HttpServletResponse.SC_BAD_GATEWAY, "Failure in worker's project database extraction");
		//}
		String path = "/WEB-INF/home.html";
		ServletContext servletContext = getServletContext();
		final WebContext ctx = new WebContext(request, response, servletContext, request.getLocale());
		ctx.setVariable("my_albums", my_albums);
		ctx.setVariable("other_albums", other_albums);
		ctx.setVariable("boss", u.getUsername());
		if (errorMessageCode != null) {
			// Error massage for empty album
			if (errorMessageCode.indexOf("1") != -1) ctx.setVariable("errorMsg", "Album name cannot be empty");
			else{
				String em = ""; // Error Message for load image part
				if (errorMessageCode.indexOf("2") != -1) em = em + "Missing title.\n";
				if (errorMessageCode.indexOf("3") != -1) em = em + "Missing image file.\n";
				if (errorMessageCode.indexOf("4") != -1) em = em + "Title not available.\n";
				if (errorMessageCode.indexOf("5") != -1) em = em + "Wrong file format.\n";
				if (errorMessageCode.indexOf("6") != -1) em = em + "File name not permitted.\n";
				if (errorMessageCode.indexOf("7") != -1) em = em + "Description cannot be empty.\n";
				ctx.setVariable("errorMsgImg", em);
			}
		}

		templateEngine.process(path, ctx, response.getWriter());
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}

	public void destroy() {
		try {
			ConnectionHandler.closeConnection(connection);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
