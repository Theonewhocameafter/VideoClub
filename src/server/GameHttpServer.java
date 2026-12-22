package server;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import com.sun.net.httpserver.HttpServer;

import service.GameService;

public class GameHttpServer {

	private static final int PORT = 8080;
	private static final int WORKER_COUNT = 4;

	public static void main(String[] args) throws IOException {
		
		final GameService service = new GameService();
		final HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
		final ExecutorService executor = Executors.newFixedThreadPool(WORKER_COUNT);
		
		server.createContext("/", new GameHandler(service));
		server.setExecutor(executor);
		
		Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override
            public void run() {
                System.out.println("[SERVER] Shutting down.");
                server.stop(0);
                executor.shutdown();
                try {
                	executor.awaitTermination(10, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                // in this project there is no persistence yet, just wait
                //service.saveData();
                //System.out.println("[SERVER] Data saved.");
            }
        }));
		
		server.start();

	}

}
