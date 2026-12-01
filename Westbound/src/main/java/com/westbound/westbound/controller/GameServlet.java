package com.westbound.westbound.controller;

import com.westbound.westbound.model.GameState;
import com.westbound.westbound.model.Scene;
import com.westbound.westbound.service.GameService;
import com.westbound.westbound.service.StoryService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/game")
public class GameServlet extends HttpServlet {
    private static final String STATE = "gameState";

    private GameService gameService;
    private boolean storyLoaded;

    @Override
    public void init() {
        try {
            gameService = new GameService(new StoryService("/story.xml"));
            storyLoaded = true;
        } catch (RuntimeException e) {
            getServletContext().log("Story failed to load: " + e.getMessage(), e);
        }
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!storyLoaded) {
            showError(req, resp, 500, "The story could not be loaded.");
            return;
        }
        super.service(req, resp);
    }

    // Show the current scene
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        GameState state = getState(req);
        if (state == null) {
            redirectTo(req, resp, "/index.jsp");
            return;
        }
        Scene scene = gameService.getCurrentScene(state);
        req.setAttribute("scene", scene);
        req.setAttribute("state", state);
        String view = state.isGameOver() ? "ending.jsp" : "game.jsp";
        req.getRequestDispatcher("/WEB-INF/views/" + view).forward(req, resp);
    }

    // Start, choose, restart
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("start".equals(action) || "restart".equals(action)) {
            req.getSession(true).setAttribute(STATE, gameService.newGame());
            redirectTo(req, resp, "/game");
            return;
        }

        if ("choose".equals(action)) {
            GameState state = getState(req);
            if (state == null) {
                redirectTo(req, resp, "/index.jsp");
                return;
            }
            if (!gameService.makeChoice(state, req.getParameter("choice"))) {
                showError(req, resp, 400, "That choice isn't available right now.");
                return;
            }
            redirectTo(req, resp, "/game");
            return;
        }

        showError(req, resp, 400, "Unknown request.");
    }

    private GameState getState(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (GameState) session.getAttribute(STATE);
    }

    private void redirectTo(HttpServletRequest req, HttpServletResponse resp, String path)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    private void showError(HttpServletRequest req, HttpServletResponse resp, int status, String message)
            throws ServletException, IOException {
        resp.setStatus(status);
        req.setAttribute("errorMessage", message);
        req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
    }
}
