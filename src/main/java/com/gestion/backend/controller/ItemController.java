package com.gestion.backend.controller;

import com.gestion.backend.dto.ItemRequest;
import com.gestion.backend.model.Item;
import com.gestion.backend.repository.ItemRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemRepository itemRepository;

    public ItemController(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @GetMapping
    public List<Item> listar(@RequestParam(required = false) String busqueda) {
        if (busqueda != null && !busqueda.isBlank()) {
            return itemRepository.findByNombreContainingIgnoreCase(busqueda);
        }
        return itemRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Item> obtener(@PathVariable Long id) {
        return itemRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Item crear(@Valid @RequestBody ItemRequest request) {
        Item item = new Item();
        aplicar(request, item);
        return itemRepository.save(item);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Item> actualizar(@PathVariable Long id, @Valid @RequestBody ItemRequest request) {
        return itemRepository.findById(id).map(item -> {
            aplicar(request, item);
            return ResponseEntity.ok(itemRepository.save(item));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!itemRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        itemRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void aplicar(ItemRequest request, Item item) {
        item.setNombre(request.nombre());
        item.setDescripcion(request.descripcion());
        item.setPrecio(request.precio());
        item.setUnidad(request.unidad());
        item.setTipo(request.tipo());
    }
}
