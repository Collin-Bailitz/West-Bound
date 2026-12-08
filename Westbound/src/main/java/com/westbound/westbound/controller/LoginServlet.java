package com.westbound.westbound.controller;
import com.westbound.westbound.service.PlayerService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.http.Cookie;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final PlayerService playerService = new PlayerService();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        boolean rememberMe = request.getParameter("rememberMe") != null;

        if (playerService.authenticate(username, password)) {

            HttpSession session = request.getSession();
            session.setAttribute("username", username);

            if (rememberMe) {
                String token = playerService.createRememberToken(username);

                Cookie cookie = new Cookie("westboundRemember", token);
                cookie.setHttpOnly(true);
                cookie.setMaxAge(60 * 60 * 24 * 30);
                cookie.setPath(request.getContextPath().isEmpty()
                        ? "/" : request.getContextPath());

                response.addCookie(cookie);

            } else {
                Cookie cookie = new Cookie("westboundRemember", "");
                cookie.setMaxAge(0);
                cookie.setPath(request.getContextPath().isEmpty()
                        ? "/" : request.getContextPath());

                response.addCookie(cookie);
            }

            response.sendRedirect(request.getContextPath() + "/game");

        } else {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp?error=true"
            );
        }
    }
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        Cookie[] cookies = request.getCookies();

        if (cookies != null) {
            for (Cookie cookie : cookies) {

                if ("westboundRemember".equals(cookie.getName())) {

                    String username =
                            playerService.findUsernameByRememberToken(
                                    cookie.getValue()
                            );

                    if (username != null) {
                        HttpSession session = request.getSession(true);
                        session.setAttribute("username", username);

                        response.sendRedirect(
                                request.getContextPath() + "/index.jsp"
                        );
                        return;
                    }
                }
            }
        }

        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

}

