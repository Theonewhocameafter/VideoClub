package client;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

public class GameClient {

	private final Scanner scanner;

	private static final String BASE_URL = "https://localhost:8080";
	private static final HttpClient client = HttpClient.newHttpClient();

	public GameClient() {
		this.scanner = new Scanner(System.in);
	}

	public static void main(String[] args) {
		new GameClient().run();
	}

	public void run() {
		boolean running = true;
		while (running) {
			printMenu();
			int option = readOption();

			switch (option) {
			case 1 -> optionListAllGames();
			case 2 -> optionConsultGameById();
			case 3 -> optionCreateRental();
			case 4 -> optionReturnRental();
			case 5 -> optionConsultActiveRentalsByCustomer();
			case 6 -> {
				System.out.println("Goodbye!");
				running = false;
			}
			default -> System.out.println("Invalid option. Please choose 1-6.");
			}
			System.out.println();
		}
	}

	private void printMenu() {
		System.out.println("=== GAME RENTAL CLIENT ===");
		System.out.println();
		System.out.println("1. List all games");
		System.out.println("2. Consult a game by ID");
		System.out.println("3. Create a rental");
		System.out.println("4. Return a rental");
		System.out.println("5. Consult active rentals by customer");
		System.out.println("6. Exit");
		System.out.println();
		System.out.print("Select an option: ");
	}

	private int readOption() {
		if (!scanner.hasNextLine()) {
			return -1;
		}
		String line = scanner.nextLine().trim();
		try {
			return Integer.parseInt(line);
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	private void optionListAllGames() {
		
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(BASE_URL + "/games"))
				.GET()
				.build();
		sendAndPrint(request);
	}

	private void optionConsultGameById() {
		
		Long gameId = readId("Enter game ID: ");
		
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(BASE_URL + "/games/" + gameId))
				.GET()
				.build();
		
		sendAndPrint(request);
	}

	private void optionCreateRental() {
	
		Long gameId = readId("Enter game ID: ");
		Long customerId = readId("Enter customer ID: ");
		
		String jsonBody = "{\"customerId\":"+ customerId + ",\"gameId\":" + gameId +   "}";
		
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(BASE_URL + "/rentals"))
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(jsonBody))
				.build();
		sendAndPrint(request);
		
	}

	private void optionReturnRental() {
		// TODO: pedir rentalId y llamar a POST /rentals/{id}/return
	}

	private void optionConsultActiveRentalsByCustomer() {
		// TODO: pedir customerId y llamar a GET /customers/{id}/rentals (o el endpoint
		// equivalente)
	}

	private void sendAndPrint(HttpRequest request) {
		try {
			HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
			System.out.println("HTTP Status: " + response.statusCode());
			System.out.println(response.body() + "\n");
			
		} catch (IOException e) {
		
			System.out.println("Connection Error: Could not reach the server at " + BASE_URL + ". Make sure server is running.\n");
			
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			System.out.println("Error: Request was interrupted. \n");
		} finally {

		}
	}

	private Long readId(String prompt) {
	    while (true) {
	        System.out.print(prompt);
	        if (!scanner.hasNextLine()) {
	            return null; // EOF
	        }
	        String line = scanner.nextLine().trim();
	        if (line.isEmpty()) {
	            System.out.println("ID cannot be empty. Try again.");
	            continue;
	        }
	        try {
	            long id = Long.parseLong(line);
	            if (id <= 0) {
	                System.out.println("ID must be a positive number. Try again.");
	                continue;
	            }
	            return id;
	        } catch (NumberFormatException e) {
	            System.out.println("Invalid ID. Please enter a numeric value.");
	        }
	    }
	}
}
