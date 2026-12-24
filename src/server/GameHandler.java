package server;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import service.GameService;
import model.Game;

public class GameHandler implements HttpHandler {

	private final GameService service;

	public GameHandler(GameService service) {
		this.service = service;
	}

	// there is going to be an ApiResponse in the future
	@Override
	public void handle(HttpExchange exchange) throws IOException {

		String path = exchange.getRequestURI().getPath();
		
		if("/games".equals(path) || path.startsWith("/games/")) {
			handleGames(exchange, path);
		} else if("/games".equals(path) || path.startsWith("/rentals/")){
			handleRentals(exchange, path);
		}
		
	}

	private void handleGames(HttpExchange exchange, String path) throws IOException {
		
		if(!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
			sendResponse(exchange, 405, "Method not allowed");
			return;
		}
		
		if("/games".equals(path) || "/games/".equals(path)) {
			List<Game> games = service.listGames();
            StringBuilder sb = new StringBuilder("Catalogue:\n");
            for (Game game : games) {
                sb.append(game.toString()).append("\n");
            }
            sendResponse(exchange, 200, sb.toString().trim());
            return;
        }
		
		String idStr = path.substring("/games/".length());
		if(idStr.contains("/")) {
			sendResponse(exchange, 404, "not found");
		}
		
		Long gameId;
		try {
			gameId = Long.parseLong(idStr);
		} catch (NumberFormatException e) {
			sendResponse(exchange, 400, "Bad Request: gameId must be numeric");
			return;
		}
		try {
			Game game = service.getGameById(gameId);
			sendResponse(exchange, 200, game.toString());
		} catch(Exception e) {
			sendResponse(exchange, 404, "Not Found: "+ e.getMessage());
		}
		
	}
	
	
	private void handleRentals(HttpExchange exchange, String path) throws IOException {
		
		if(!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
			sendResponse(exchange, 405, "Method not allowed");
			return;
		}
		
		//TODO: when changing to JSON, I'll complete the full handle logic
		
	}
	
	// no ApiResponse. Just for now I will use plain text
	private void sendResponse(HttpExchange exchange,int statusCode, String body) throws IOException {
		
		byte[] data = body.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
		exchange.sendResponseHeaders(statusCode, data.length);
		try(OutputStream out = exchange.getResponseBody()){
			out.write(data);
		}
		
	}
}
