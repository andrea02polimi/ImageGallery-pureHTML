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
import org.thymeleaf.context.WebContext;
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
		request.setCharacterEncoding("UTF-8");
		response.setContentType("text/html;charset=UTF-8");
		
		String errorMessage = "";
		boolean wrongInput = false;
		
		String email = null;
		String usrn = null;
		String pwd = null;
		String rpwd = null;

		if(request.getParameter("username") != null){
			usrn = StringEscapeUtils.escapeJava(request.getParameter("username"));
		}
		if(request.getParameter("email") != null){
			email = StringEscapeUtils.escapeJava(request.getParameter("email"));
		}
		if(request.getParameter("pwd") != null){
			pwd = StringEscapeUtils.escapeJava(request.getParameter("pwd"));
		}
		if(request.getParameter("rpwd") != null){
			rpwd = StringEscapeUtils.escapeJava(request.getParameter("rpwd"));
		}
				
		if (usrn == null || email == null || pwd == null || rpwd == null || usrn.isEmpty() || email.isEmpty() || pwd.isEmpty() || rpwd.isEmpty()) {
			errorMessage = errorMessage + "Missing value.\n";
			wrongInput = true;
		}
		
		if(usrn.contains(" ") || usrn.contains("+") || usrn.contains("%") || usrn.contains("/") || 
        		usrn.contains("\\") || usrn.contains(",") || usrn.contains(".") || usrn.contains("<")
        		|| usrn.contains(">") || usrn.contains(":") || usrn.contains("\"") || usrn.contains("|") || 
        		usrn.contains("?") || usrn.contains("*") || usrn.contains("=")){
			errorMessage = errorMessage + "Invalid Username.\n";
			wrongInput = true;
        }
	
		if (!(email == null || email.isEmpty()) && !checkEmailFormat(email)) {
			errorMessage = errorMessage + "Invalid email.\n";
			wrongInput = true;
		}
		if(rpwd != null && !rpwd.equals(pwd)) {
			errorMessage = errorMessage + "Second password is different from first.\n";
			wrongInput = true;
		}
		UserDAO userDAO = new UserDAO(connection);
		try {
			if(!wrongInput) userDAO.registerUser(usrn, email, Security.hashPassword(pwd));
		}catch(java.sql.SQLIntegrityConstraintViolationException e) {
			errorMessage = errorMessage + "Unsername not available.";
			wrongInput = true;
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Registration failed.");
		}
		if(!wrongInput){
			String ctxpath = getServletContext().getContextPath();
			User u = new User();
			u.setEmail(email);
			u.setUsername(usrn);
			u.setPassword(Security.hashPassword(pwd));
			request.getSession().setAttribute("user", u);
			String path = ctxpath + "/HomeRedirect";
			response.sendRedirect(path);
		}
		else {
			String path;
			ServletContext servletContext = getServletContext();
			final WebContext ctx = new WebContext(request, response, servletContext, request.getLocale());
			ctx.setVariable("errorMsgRegister", errorMessage);
			path = "/index.html";
			templateEngine.process(path, ctx, response.getWriter());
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
