package it.polimi.tiw.controllers;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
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
import it.polimi.tiw.beans.Image;
import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.AlbumDAO;
import it.polimi.tiw.dao.CellDAO;
import it.polimi.tiw.dao.ImageDAO;
import it.polimi.tiw.utils.ConnectionHandler;

@WebServlet("/AlbumRedirect")
public class AlbumRedirect extends HttpServlet{

	private static final long serialVersionUID = 1L;

	private Connection connection;
	private TemplateEngine templateEngine;
	
	public AlbumRedirect() {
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
	
	public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException{
		String loginpath = getServletContext().getContextPath() + "/index.html";
		HttpSession s = request.getSession();
		if (s.isNew() || s.getAttribute("user") == null) {
			response.sendRedirect(loginpath);
			return;
		}
		
		User user = (User) s.getAttribute("user");
		
		ImageDAO imageDAO = new ImageDAO(connection);
				
		List<Image> images = null;
		List<Image> albumImages = new ArrayList<>();
		List<Integer> imagesId = new ArrayList<>();
		Image image = null;
		//int idImage = 0;
		Boolean setVisible=false;
		List<Album> albums = new ArrayList<>();
				
		try {
			images = imageDAO.getImagesByUsername(user.getUsername());
		} catch (SQLException e) {
			System.out.println(e);
		}
		
		AlbumDAO albumDAO = new AlbumDAO(connection);
		CellDAO cellDAO = new CellDAO(connection);
		
		int start_position = 1; 

		int hasnext = 0;
		
		String album_id = request.getParameter("idAlbum");
		
		try {
			albums = albumDAO.getAlbumsByUser(user.getUsername(), false);
			for(int i = 0; i<albums.size();i++) {
				if(albums.get(i).getIdAlbum()==Integer.parseInt(album_id)) {
					setVisible = true;
				}
			}
		} catch (NumberFormatException | SQLException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		
		
		try {
			imagesId = cellDAO.getIdImagesByAlbum(Integer.parseInt(album_id));
			if(setVisible) {
				for(int i=0; i<imagesId.size(); i++) {
					for(int j=0; j<images.size(); j++) {
						if(imagesId.get(i)==images.get(j).getIdImage()) {
							images.remove(j);
						}
					}
				}
			}
		} catch (NumberFormatException | SQLException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		
		
		String req_start_position = request.getParameter("start_position");
		if(req_start_position != null && !req_start_position.equals("")) {//start position deve essere (5*n)+1, forse conviene fare partire la posizione da 0 così controlliamo che sia un multiplo di 5
			start_position = Integer.parseInt(req_start_position);
			try {
				if (start_position % 5 != 1 || start_position > Integer.parseInt(cellDAO.getAlbumSize(Integer.parseInt(album_id)))){
					response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Bad request");
					return;
				}
			} catch (NumberFormatException | SQLException | IOException e) {
				response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
				e.printStackTrace();
				return;
			}
			
		}
		if(start_position+5<=imagesId.size()) {
			hasnext=1;
		}
		
		/*for(int i=0; i<5; i++) {
			try {
				idImage = cellDAO.getIdImageByPosition(start_position+i, Integer.parseInt(album_id));
				image = imageDAO.getImage(idImage);
				albumImages.add(image);
			} catch (NumberFormatException | SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}*/
		
		List<Image> sortedImagesList = null;
		try {
			sortedImagesList = imageDAO.getSortedImagesList(Integer.parseInt(album_id));
		} catch (SQLException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		int n = (sortedImagesList.size()/5) + 1;
		while(sortedImagesList.size()<=5*n) {
			sortedImagesList.add(null);
		}
		for(int i=0; i<5; i++) {
			image = sortedImagesList.get(start_position + i - 1);
			albumImages.add(image);
		}
		
		
		String title = null;
		
		try {
			Album album = albumDAO.getAlbumByID(Integer.parseInt(album_id));
			title = album.getTitle();
			if(title == null || title.isEmpty()) {
				response.sendError(HttpServletResponse.SC_NOT_FOUND, "Album not found");
			}
		} catch (NumberFormatException | SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		String path = "/WEB-INF/album.html";
		ServletContext servletContext = getServletContext();
		final WebContext ctx = new WebContext(request, response, servletContext, request.getLocale());
		ctx.setVariable("album_name", title);
		ctx.setVariable("images", images);
		ctx.setVariable("start_position", start_position);
		ctx.setVariable("hasnext", hasnext);
		ctx.setVariable("album_images", albumImages);
		ctx.setVariable("setVisible", setVisible);
		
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
