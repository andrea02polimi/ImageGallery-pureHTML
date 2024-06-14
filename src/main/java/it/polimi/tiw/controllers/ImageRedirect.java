package it.polimi.tiw.controllers;

import java.io.IOException;

import java.sql.Connection;
import java.util.Date;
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
import it.polimi.tiw.beans.Comment;
import it.polimi.tiw.beans.Image;
import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.AlbumDAO;
import it.polimi.tiw.dao.CellDAO;
import it.polimi.tiw.dao.CommentDAO;
import it.polimi.tiw.dao.ImageDAO;
import it.polimi.tiw.utils.ConnectionHandler;

@WebServlet("/ImageRedirect")
public class ImageRedirect extends HttpServlet{

	private static final long serialVersionUID = 1L;
	private Connection connection;
	private TemplateEngine templateEngine;
	
	public ImageRedirect() {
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
	
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException{
		String loginpath = getServletContext().getContextPath() + "/index.html";
		HttpSession s = request.getSession();
		if (s.isNew() || s.getAttribute("user") == null) {
			response.sendRedirect(loginpath);
			return;
		}

		request.setCharacterEncoding("UTF-8");
		response.setContentType("text/html;charset=UTF-8");
		
		String errorMsg = request.getParameter("em");
		
		User user = (User) s.getAttribute("user");
		Boolean canDelete = false;
		
		
		AlbumDAO albumDAO = new AlbumDAO(connection);
		ImageDAO imageDAO = new ImageDAO(connection);
		CommentDAO commentDAO = new CommentDAO(connection);
		CellDAO cellDAO = new CellDAO(connection);
		
		String album_id = request.getParameter("idAlbum");
		String image_id = request.getParameter("idImage");
		String imagePath = "";
		
		try {
			if(!cellDAO.getIdImagesByAlbum(Integer.parseInt(album_id)).contains(Integer.parseInt(image_id))) {
				response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Image not in this album");
				return;
			}
		} catch (NumberFormatException | SQLException e2) {
			// TODO Auto-generated catch block
			e2.printStackTrace();
		}
		
		try {
			imagePath = imageDAO.getImage(Integer.parseInt(image_id)).getPath();
		} catch (SQLException | NumberFormatException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		
		int idImage = Integer.parseInt(image_id);
		
		List<Comment> comments = null;
		
		String albumTitle = null;
		String imageTitle = null;
		String imageDescription = null;
		String imageUser = null;
		String imageDate = null;
		
		
		int albumId = 0;
		
		try {
			Album album = albumDAO.getAlbumByID(Integer.parseInt(album_id));
			Image image = imageDAO.getImage(Integer.parseInt(image_id));
			albumTitle = album.getTitle();
			imageTitle = image.getTitle();
			imageDescription = image.getDescription();
			imageUser = image.getUser();
			imageDate = image.getDate().toString();
			albumId = album.getIdAlbum();
			comments = commentDAO.getCommentsByImage(Integer.parseInt(image_id));
			
			String userWhoDeleteAlbum = albumDAO.getUserOfAlbum(Integer.parseInt(album_id));
			String userWhoDeleteImage = imageDAO.getUserOfImage(Integer.parseInt(image_id));
			
			if(user.getUsername().contentEquals(userWhoDeleteImage) && user.getUsername().contentEquals(userWhoDeleteAlbum)) {
				canDelete = true;
			}
			
		} catch (NumberFormatException | SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		String path = "/WEB-INF/image.html";
		ServletContext servletContext = getServletContext();
		final WebContext ctx = new WebContext(request, response, servletContext, request.getLocale());
		ctx.setVariable("nomeAlbum", albumTitle);
		ctx.setVariable("imageTitle", imageTitle);
		ctx.setVariable("imageDescription", imageDescription);
		ctx.setVariable("imagePath", imagePath);
		ctx.setVariable("imageUser", imageUser);
		ctx.setVariable("imageDate", imageDate);
		ctx.setVariable("comments", comments);
		ctx.setVariable("imageId", idImage);
		ctx.setVariable("albumId", albumId);
		ctx.setVariable("canDelete", canDelete);
		if (errorMsg != null && errorMsg.equals("8")) {
			ctx.setVariable("errorMsg", "Comment cannot be empty.");
		}		
		templateEngine.process(path, ctx, response.getWriter());
	}

	public void destroy() {
		try {
			ConnectionHandler.closeConnection(connection);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
