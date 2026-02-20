package org.example.controller;


import io.swagger.v3.oas.annotations.Operation;
import org.example.model.Client;
import org.example.model.Contact;
import org.example.repository.ClientRepository;
import org.example.repository.ContactRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ContactController {

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private ClientRepository clientRepository;

    @GetMapping("/contacts")
    @Operation(summary = "Получить все контакты")
    public List<Contact> getAllContacts() {
        return contactRepository.findAll();
    }

    @GetMapping("/contacts/{id}")
    @Operation(summary = "Получить контакт по ID")
    public Contact getContactById(@PathVariable Long id) {
        return contactRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Контакт не найден"));
    }

    @GetMapping("/clients/{clientId}/contacts")
    @Operation(summary = "Получить контакты клиента")
    public List<Contact> getContactsByClientId(@PathVariable Long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Клиент не найден");
        }
        return contactRepository.findByClientId(clientId);
    }

    @PostMapping("/clients/{clientId}/contacts")
    @Operation(summary = "Создать контакт для клиента")
    @ResponseStatus(HttpStatus.CREATED)
    public Contact createContact(@PathVariable Long clientId, @RequestBody Contact contact) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Клиент не найден"));

        contact.setClient(client);
        return contactRepository.save(contact);
    }

    @PutMapping("/contacts/{id}")
    @Operation(summary = "Обновить контакт")
    public Contact updateContact(@PathVariable Long id, @RequestBody Contact contact) {
        if (!contactRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Контакт не найден");
        }
        contact.setId(id);
        return contactRepository.save(contact);
    }

    @DeleteMapping("/contacts/{id}")
    @Operation(summary = "Удалить контакт")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteContact(@PathVariable Long id) {
        if (!contactRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Контакт не найден");
        }
        contactRepository.deleteById(id);
    }
}
