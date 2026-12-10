package fr.fouad.demo.gestion_clients;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

	private final Map<Long, Client> clients = new ConcurrentHashMap<>();
	private final AtomicLong prochainId = new AtomicLong(1);

	@GetMapping
	public List<Client> recupererTousLesClients() {
		return new ArrayList<>(clients.values());
	}

	@GetMapping("/{id}")
	public ResponseEntity<Client> recupererClient(@PathVariable Long id) {
		Client client = clients.get(id);
		return client == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(client);
	}

	@PostMapping
	public ResponseEntity<Client> creerClient(@RequestBody Client client) {
		client.setId(prochainId.getAndIncrement());
		clients.put(client.getId(), client);
		return ResponseEntity.status(HttpStatus.CREATED).body(client);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Client> modifierClient(@PathVariable Long id, @RequestBody Client client) {
		if (!clients.containsKey(id)) {
			return ResponseEntity.notFound().build();
		}
		client.setId(id);
		clients.put(id, client);
		return ResponseEntity.ok(client);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> supprimerClient(@PathVariable Long id) {
		return clients.remove(id) == null
				? ResponseEntity.notFound().build()
				: ResponseEntity.noContent().build();
	}
}
