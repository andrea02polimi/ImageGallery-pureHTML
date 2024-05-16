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

import it.polimi.tiw.beans.Comment;
import it.polimi.tiw.beans.Image;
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
    
    public void init() throws ServletException {
		ServletContext servletContext = getServletContext();
		ServletContextTemplateResolver templateResolver = new ServletContextTemplateResolver(servletContext);
		templateResolver.setTemplateMode(TemplateMode.HTML);
		this.templateEngine = new TemplateEngine();
		this.templateEngine.setTemplateResolver(templateResolver);
		templateResolver.setSuffix(".html");
		connection = ConnectionHandler.getConnection(getServletContext());
	}
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	String loginpath = getServletContext().getContextPath() + "/index.html";
		HttpSession s = request.getSession();
		if (s.isNew() || s.getAttribute("user") == null) {
			response.sendRedirect(loginpath);
			return;
		}
		
		User user = (User) s.getAttribute("user");
    	
    	CommentDAO commentDAO = new CommentDAO(connection);
    	ImageDAO imageDAO = new ImageDAO(connection);
    	
    	String imagePath = null;
    	List<Comment> comments = null;
    	Image image = null;
    	
    	String imageId = null;
    	String comment = null;
    	String albumId = null;
    	
    	imageId = request.getParameter("imageId");
    	comment = request.getParameter("comment");
    	albumId = request.getParameter("albumId");
    	
    	int idImmagine = Integer.parseInt(imageId);
    	int idAlbum = Integer.parseInt(albumId);
    	
    	if (comment == null || comment.isEmpty()) {
    		s.setAttribute("errorMsg", "Comment cannot be empty");
    	}else {
    		try {
    			commentDAO.createComment(user.getUsername(), comment, Integer.parseInt(imageId));
    			comments = commentDAO.getCommentsByImage(Integer.parseInt(imageId));
    		} catch (NumberFormatException | SQLException e) {
    			// TODO Auto-generated catch block
    			e.printStackTrace();
    		}
    	}
    	
    	try {
			image = imageDAO.getImage(Integer.parseInt(imageId));
		} catch (NumberFormatException | SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		imagePath = image.getPath();
    	
    	//String path = "/WEB-INF/image.html";
		//ServletContext servletContext = getServletContext();
		//final WebContext ctx = new WebContext(request, response, servletContext, request.getLocale());
		//ctx.setVariable("comments", comments);
		//ctx.setVariable("imagePath", imagePath);
		//ctx.setVariable("imageId", idImmagine);
		//ctx.setVariable("albumId", idAlbum);
		
		//templateEngine.process(path, ctx, response.getWriter());
		
    	String ctxpath = getServletContext().getContextPath();
		String path = ctxpath + "/ImageRedirect?idImage=" + imageId + "&" + "idAlbum=" + albumId + "&" + "imagePath=" + imagePath;
		response.sendRedirect(path);
    	
    }
    
    public void destroy() {
		try {
			ConnectionHandler.closeConnection(connection);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
