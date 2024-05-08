package it.polimi.tiw.controllers;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.regex.Pattern;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringEscapeUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ServletContextTemplateResolver;

import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.UserDAO;
import it.polimi.tiw.utils.ConnectionHandler;
import it.polimi.tiw.utils.Security;


@WebServlet("/Register")
public class Register extends HttpServlet{
	private static final long serialVersionUID = 1L;
	private Connection connection = null;
	private TemplateEngine templateEngine;
	
	public Register() {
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
		String email = null;
		String usrn = null;
		String pwd = null;
		String rpwd = null;
		
		try {
			usrn = StringEscapeUtils.escapeJava(request.getParameter("username"));
			email = StringEscapeUtils.escapeJava(request.getParameter("email"));
			pwd = StringEscapeUtils.escapeJava(request.getParameter("pwd"));
			rpwd = StringEscapeUtils.escapeJava(request.getParameter("rpwd"));
			
			System.out.println(pwd);
			System.out.println(rpwd);
			
			if (usrn == null || email == null || pwd == null || rpwd == null || usrn.isEmpty() || email.isEmpty() || pwd.isEmpty() || rpwd.isEmpty()) {
				throw new Exception("Missing or empty credential value");
			}

		} catch (Exception e) {
			// for debugging only e.printStackTrace();
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing credential value");
			return;
		}
		
		
		if (!checkEmailFormat(email)) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Wrong email");
		}
		else {
			if(!rpwd.equals(pwd)) {
				response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Second password is different from first");
			}
			else {
				UserDAO userDAO = new UserDAO(connection);
				try {
					userDAO.registerUser(usrn, email, Security.hashPassword(pwd));
				}catch(SQLException e) {
					e.printStackTrace();
					return;
				}
				String ctxpath = getServletContext().getContextPath();
				User u = new User();
				u.setEmail(email);
				u.setUsername(usrn);
				u.setPassword(Security.hashPassword(pwd));
				request.getSession().setAttribute("user", u);
				String path = ctxpath + "/HomeRedirect";
				response.sendRedirect(path);
			}
		}
	}
	
	private boolean checkEmailFormat(String email){
		return Pattern.compile("^(?=.{1,64}@)[A-Za-z0-9_-]+(\\.[A-Za-z0-9_-]+)*@" 
		        + "[^-][A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*(\\.[A-Za-z]{2,})$")
				.matcher(email).matches();
	}
	
	public void destroy() {
		try {
			ConnectionHandler.closeConnection(connection);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
