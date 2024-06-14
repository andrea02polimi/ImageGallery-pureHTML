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
import it.polimi.tiw.dao.AlbumDAO;
//import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.CellDAO;
import it.polimi.tiw.dao.ImageDAO;
import it.polimi.tiw.utils.ConnectionHandler;

@WebServlet("/AddImageToAlbum")
public class AddImageToAlbum extends HttpServlet{

	private static final long serialVersionUID = 1L;
	private Connection connection;
    private TemplateEngine templateEngine;
    
    public AddImageToAlbum() {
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
		
		int idImage = -1;
        int idAlbum = -1;
		
		String req_idImage = request.getParameter("idImage");
		String req_idAlbum = request.getParameter("idAlbum");
		try {
			idImage = Integer.parseInt(req_idImage);
			idAlbum = Integer.parseInt(req_idAlbum);
		} catch (NumberFormatException e) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid album and image id");
			return;
		}
		
		User user = (User) s.getAttribute("user");
		/*controllo che l'album appartenga all'utente*/
		AlbumDAO albumDAO = new AlbumDAO(connection);
		String albumUsername = null;
		try {
			albumUsername = albumDAO.getUserOfAlbum(idAlbum);
		} catch (SQLException e1) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unable to find album's user");
			return;
		}
		if(!user.getUsername().equals(albumUsername)) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "you are not allowed to add into this album");
			return;
		}
		
		/*controllo che l'immagine appartenga all'utente*/
		ImageDAO imageDAO = new ImageDAO(connection);
		String imageUsername = null;
		try {
			imageUsername = imageDAO.getUserOfImage(idImage);
		} catch (SQLException e1) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unable to find image's user");
			return;
		}
		if(!user.getUsername().equals(imageUsername)) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "you are not allowed to add this image");
			return;
		}
		
		
		CellDAO cellDAO = new CellDAO(connection);
		
		try {
			int position = cellDAO.getLastPosition(idAlbum);
			cellDAO.addImageInAlbum(idAlbum,idImage,position+1);
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unable to add image into album");
		}
		
		response.sendRedirect(String.format("./AlbumRedirect?idAlbum=%d", idAlbum));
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
