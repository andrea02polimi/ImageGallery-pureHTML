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

//import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.CellDAO;
import it.polimi.tiw.utils.ConnectionHandler;

@WebServlet("/AddImageToAlbum")
public class AddImageToAlbum extends HttpServlet{

	private static final long serialVersionUID = 1L;
	
	private Connection connection;

    private TemplateEngine templateEngine;
    
    public AddImageToAlbum() {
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
        int idImage;
        int idAlbum;
 
        String loginpath = getServletContext().getContextPath() + "/index.html";
		HttpSession s = request.getSession();
		if (s.isNew() || s.getAttribute("user") == null) {
			response.sendRedirect(loginpath);
			return;
		}
		
		//User user = (User) s.getAttribute("user");
		
		String req_idImage = request.getParameter("idImage");
		idImage = Integer.parseInt(req_idImage);
		String req_idAlbum = request.getParameter("idAlbum");
		idAlbum = Integer.parseInt(req_idAlbum);
		
		CellDAO cellDAO = new CellDAO(connection);
		
		try {
			cellDAO.addImageIntoAlbum(idImage, idAlbum);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		response.sendRedirect(String.format("./AlbumRedirect?idAlbum=%d", idAlbum));
    }
	
	public void destroy() {
		try {
			ConnectionHandler.closeConnection(connection);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
