package com.westbound.westbound.controller;

import com.westbound.westbound.service.PlayerService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    private final PlayerService playerService = new PlayerService();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        String username = null;

        // Get the username from the current session
        if (session != null) {
            username = (String) session.getAttribute("username");
        }

        // If there is no session, check the remember-me cookie
        if (username == null) {
            Cookie[] cookies = request.getCookies();

            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if ("westboundRemember".equals(cookie.getName())) {
                        username = playerService.findUsernameByRememberToken(
                                cookie.getValue()
                        );
                        break;
                    }
                }
            }
        }

        // Revoke the saved remember-me token
        if (username != null) {
            playerService.clearRememberToken(username);
        }

        // Invalidate the current session
        if (session != null) {
            session.invalidate();
        }

        // Expire the browser cookie
        Cookie expiredCookie = new Cookie("westboundRemember", "");
        expiredCookie.setMaxAge(0);
        expiredCookie.setHttpOnly(true);

        String path = request.getContextPath().isEmpty()
                ? "/" : request.getContextPath();

        expiredCookie.setPath(path);
        response.addCookie(expiredCookie);

        // Return to the login page
        response.sendRedirect(request.getContextPath() + "/login");
    }
}

