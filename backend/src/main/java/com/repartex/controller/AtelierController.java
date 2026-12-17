package com.repartex.controller;

import com.repartex.model.Atelier;
import com.repartex.service.AtelierService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Endpoints REST des ateliers. */
@RestController
@RequestMapping("/api/ateliers")
@Tag(name = "Ateliers")
public class AtelierController {

    private final AtelierService service;

    public AtelierController(AtelierService service) {
        this.service = service;
    }

    @GetMapping
    public List<Atelier> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    public Atelier trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Atelier creer(@Valid @RequestBody Atelier atelier) {
        return service.creer(atelier);
    }

    @PutMapping("/{id}")
    public Atelier modifier(@PathVariable Long id, @Valid @RequestBody Atelier atelier) {
        return service.modifier(id, atelier);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
