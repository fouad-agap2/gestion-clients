package fr.fouad.demo.gestion_clients;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class AppTest {

	private ClientController controller;

	@BeforeEach
	void setUp() {
		controller = new ClientController();
	}

	@Test
	void doitCreerUnClient() {
		Client client = new Client(null, "Alice", "alice@example.com");

		ResponseEntity<Client> reponse = controller.creerClient(client);

		assertEquals(HttpStatus.CREATED, reponse.getStatusCode());
		assertNotNull(reponse.getBody());
		assertEquals(1L, reponse.getBody().getId());
		assertEquals("Alice", reponse.getBody().getNom());
	}

	@Test
	void doitRecupererTousLesClients() {
		controller.creerClient(new Client(null, "Alice", "alice@example.com"));
		controller.creerClient(new Client(null, "Bob", "bob@example.com"));

		assertEquals(2, controller.recupererTousLesClients().size());
	}

	@Test
	void doitRecupererUnClientExistant() {
		Client cree = controller.creerClient(new Client(null, "Alice", "alice@example.com")).getBody();

		ResponseEntity<Client> reponse = controller.recupererClient(cree.getId());

		assertEquals(HttpStatus.OK, reponse.getStatusCode());
		assertEquals("Alice", reponse.getBody().getNom());
	}

	@Test
	void doitRetourner404PourUnClientInconnu() {
		ResponseEntity<Client> reponse = controller.recupererClient(999L);

		assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
	}

	@Test
	void doitModifierUnClientExistant() {
		Client cree = controller.creerClient(new Client(null, "Alice", "alice@example.com")).getBody();

		ResponseEntity<Client> reponse = controller.modifierClient(
				cree.getId(), new Client(null, "Alice Modifiee", "alice.modifiee@example.com"));

		assertEquals(HttpStatus.OK, reponse.getStatusCode());
		assertEquals("Alice Modifiee", reponse.getBody().getNom());
		assertEquals(cree.getId(), reponse.getBody().getId());
	}

	@Test
	void doitRetourner404LorsDeLaModificationDUnClientInconnu() {
		ResponseEntity<Client> reponse = controller.modifierClient(
				999L, new Client(null, "Inconnu", "inconnu@example.com"));

		assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
	}

	@Test
	void doitSupprimerUnClientExistant() {
		Client cree = controller.creerClient(new Client(null, "Alice", "alice@example.com")).getBody();

		ResponseEntity<Void> reponse = controller.supprimerClient(cree.getId());

		assertEquals(HttpStatus.NO_CONTENT, reponse.getStatusCode());
		assertEquals(HttpStatus.NOT_FOUND,
				controller.recupererClient(cree.getId()).getStatusCode());
	}

	@Test
	void doitRetourner404LorsDeLaSuppressionDUnClientInconnu() {
		ResponseEntity<Void> reponse = controller.supprimerClient(999L);

		assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
	}
}