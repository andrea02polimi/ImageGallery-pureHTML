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

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ServletContextTemplateResolver;

import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.CommentDAO;
import it.polimi.tiw.dao.ImageDAO;
import it.polimi.tiw.utils.ConnectionHandler;

@WebServlet("/AddComment")
public class AddComment extends HttpServlet{

	private static final long serialVersionUID = 1L;
	private Connection connection;
	private TemplateEngine templateEngine;
    
    public AddComment() {
		super();
	}
    
    @Override
    public void init() throws ServletException {
		ServletContext servletContext = getServletContext();
		ServletContextTemplateResolver templateResolver = new ServletContextTemplateResolver(servletContext);
		templateResolver.setTemplateMode(TemplateMode.HTML);
		this.templateEngine = new TemplateEngine();
		this.templateEngine.setTemplateResolver(templateResolver);
		templateResolver.setSuffix(".html");
		connection = ConnectionHandler.getConnection(getServletContext());
	}
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	String loginpath = getServletContext().getContextPath() + "/index.html";
		HttpSession s = request.getSession();
		if (s.isNew() || s.getAttribute("user") == null) {
			response.sendRedirect(loginpath);
			return;
		}

		request.setCharacterEncoding("UTF-8");
		response.setContentType("text/html;charset=UTF-8");
		
		User user = (User) s.getAttribute("user");
    	
    	CommentDAO commentDAO = new CommentDAO(connection);
		ImageDAO imageDAO = new ImageDAO(connection);
    	
    	String imageId = null;
    	String comment = null;
    	String albumId = null;
    	
    	imageId = request.getParameter("imageId");
    	comment = request.getParameter("comment");
		if(comment != null) {
			comment = comment.trim();
		}
		
		try {
			if (imageDAO.getImage(Integer.parseInt(imageId)) == null) {
					response.sendError(HttpServletResponse.SC_NOT_FOUND, "Image not found");
					return;
				}
		} catch (NumberFormatException | SQLException e1) {
			System.out.println("Errore image DAO");
		}
    	albumId = request.getParameter("albumId");
    	
    	
    	if (!(comment == null || comment.isEmpty())) {
    		try {
    			commentDAO.createComment(user.getUsername(), comment, Integer.parseInt(imageId));
    		} catch (NumberFormatException e) {
    			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Image's id must be an integer value");
    			return;
    		} catch (SQLException e) {
    			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unable to create comment");
    			return;
    		}
    	}
		
    	String ctxpath = getServletContext().getContextPath();
		String path = ctxpath + "/ImageRedirect?idImage=" + imageId + "&" + "idAlbum=" + albumId;
		if (comment == null || comment.isEmpty()) path = path + "&em=8";
		response.sendRedirect(path);
    	
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }
    
    
    @Override
    public void destroy() {
		try {
			ConnectionHandler.closeConnection(connection);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
