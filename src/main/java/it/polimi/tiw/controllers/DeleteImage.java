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
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ServletContextTemplateResolver;

import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.CellDAO;
import it.polimi.tiw.dao.ImageDAO;
import it.polimi.tiw.utils.ConnectionHandler;

@WebServlet("/DeleteImage")
public class DeleteImage extends HttpServlet{

	private static final long serialVersionUID = 1L;
	private Connection connection;
	private TemplateEngine templateEngine;
	
	public DeleteImage() {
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
		String path = null;
		
		ImageDAO imageDAO = new ImageDAO(connection);
		CellDAO cellDAO = new CellDAO(connection);
		
		String imageIdParam = null;
		String albumIdParam = null;
		
    	
    	imageIdParam = request.getParameter("imageId");
    	albumIdParam = request.getParameter("albumId");

		int idAlbum;
		int idImage;
		try {
			idAlbum = Integer.parseInt(albumIdParam);
			idImage = Integer.parseInt(imageIdParam);
		} catch (NumberFormatException e) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid album or image id");
			return;
		}
    	
    	try {
    		
    		String imageOwner = imageDAO.getUserOfImage(idImage);
    		
    		if(imageOwner != null && imageOwner.equals(user.getUsername())) {
    			
    			List<Integer> albums = cellDAO.getIdAlbumsByImage(idImage);
        		
        		for(int album : albums) {
        			int imgPos = cellDAO.getPosition(idImage, album);
            		cellDAO.alignPositions(imgPos, album);
        		}
        		
        		//devo ritornare all'album, per farlo mi serve l'id dell'album a cui apparteneva prima l'immagine
    			imageDAO.deleteImage(idImage);
    		}else{
				response.sendError(HttpServletResponse.SC_BAD_REQUEST, "It's not your image, you can't delete it!");
				return;
			}
		
    	} catch (SQLException e) {
			System.out.println("Errore db mentre si cancella immagine");
		}
    	
    	request.getSession().setAttribute("user", user);
		path = getServletContext().getContextPath() + "/AlbumRedirect?idAlbum=" + albumIdParam;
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
