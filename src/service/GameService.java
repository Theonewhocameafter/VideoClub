package service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import model.Game;
import model.Rental;

public class GameService {

	private Map<Long, Game> games;
	// since I just want to practice, clients will be just numbers
	private Set<Long> customers;
	private Map<Long, Rental> rentals;
	private final AtomicLong rentalIdGenerator = new AtomicLong();

	public GameService() {
	    this.games = new ConcurrentHashMap<>();
	    this.customers = ConcurrentHashMap.newKeySet();
	    this.rentals = new ConcurrentHashMap<>();
	    createInitialData();
	}

	
	
	public GameService(Map<Long, Game> games, Set<Long> clients, Map<Long, Rental> rentals) {
		this.games = new ConcurrentHashMap<Long, Game>();
		this.customers = clients;
		this.rentals = rentals;
	}
	
	

	public List<Game> listGames() {
		return List.copyOf(games.values());
	}
	
	public Rental getRental(Long rentalId) {
        if (rentalId == null) {
            throw new IllegalArgumentException("rentalId must not be null");
        }
        return rentals.get(rentalId);
    }

	public void createInitialData() {
		Game eldenRing = new Game((long) 101, "Elden Ring", List.of("PS5", "PC", "Switch2"), 2);
		Game hades = new Game((long) 102, "Hades", List.of("PS5", "PS4,", "PC", "Switch"), 1);
		Game stellarBlade = new Game((long) 104, "Stellar Blade", List.of("PS5", "PC", "Switch2"), 0);

		addGame(eldenRing);
		addGame(hades);
		addGame(stellarBlade);
	}

	
	public Game getGameById(Long gameId) {
		if (gameId == null) {
			throw new IllegalArgumentException("gameId must not be null");
		}
		return games.get(gameId);
	}
	
	

	public void addGame(Game game) {
		if (game == null) {
			throw new IllegalArgumentException("game must not be null");
		}
		Game existing = games.putIfAbsent(game.getId(), game);
		if (existing != null) {
			throw new IllegalArgumentException("Game already exists: " + game.getId());
		}
	}
	
	

	public Rental rentGame(Long customerId, Long gameId) {

		if (gameId == null) {
			throw new IllegalArgumentException("gameId must not be null");
		}
		if (!customers.contains(customerId)) {
			throw new IllegalArgumentException("customer is not registered");
		}
		Game game = games.get(gameId);
		if (game == null) {
			throw new IllegalArgumentException("Unknown game: " + gameId);
		}

		if (!game.tryBorrow()) {
			throw new IllegalStateException("No available copies for game: " + gameId);
		}

		try {
			long rentalId = rentalIdGenerator.incrementAndGet();
			Rental rental = new Rental(rentalId, customerId, gameId);
			rentals.put(rentalId, rental);
			return rental;
		} catch (RuntimeException e) {
			game.returnCopy();
			throw e;
		}

	}

	
	
	public void registerCustomer(Long customerId) {
		if (customerId == null) {
			throw new IllegalArgumentException("customerId must not be null");
		}
		if (!customers.add(customerId)) {
			throw new IllegalArgumentException("Customer already registered: " + customerId);
		}
	}
	
	

	public boolean returnGame(Long rentalId) {
		if (rentalId == null) {
			throw new IllegalArgumentException("rentalId must not be null");
		}
		Rental rental = rentals.get(rentalId);
		if (rental == null) {
			throw new IllegalArgumentException("Unknown rental: " + rentalId);
		}
		Game game = games.get(rental.getGameId());
		if (game == null) {
			throw new IllegalStateException(
					"Data corruption: rental " + rentalId + " references mssing game " + rental.getGameId());
		}

		if (!rental.markAsReturned()) {
			return false;
		}
		game.returnCopy();
		return true;
	}

	
	
	public List<Rental> getRentalsByCustomer(Long customerId) {
		if (customerId == null) {
			throw new IllegalArgumentException("customerId must not be null");
		}
		return rentals.values().stream().filter(r -> customerId.equals(r.getCustomerId())).toList();
	}

	
	
	public List<Rental> getActiveRentalsByCustomer(Long customerId) {
		return getRentalsByCustomer(customerId).stream().filter(r -> !r.isReturned()).toList();
	}

}
