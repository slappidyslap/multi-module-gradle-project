package kg.musabaev.manager;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/managers")
@RequiredArgsConstructor
public class ManagerController {

    private final ManagerRepository managerRepository;

    private final ObjectMapper objectMapper;

    @GetMapping
    public PagedModel<Manager> getAll(Pageable pageable) {
        Page<Manager> managers = managerRepository.findAll(pageable);
        return new PagedModel<>(managers);
    }

    @GetMapping("/{id}")
    public Manager getOne(@PathVariable Long id) {
        Optional<Manager> managerOptional = managerRepository.findById(id);
        return managerOptional.orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity with id `%s` not found".formatted(id)));
    }

    @GetMapping("/by-ids")
    public List<Manager> getMany(@RequestParam List<Long> ids) {
        return managerRepository.findAllById(ids);
    }

    @PostMapping
    public Manager create(@RequestBody Manager manager) {
        return managerRepository.save(manager);
    }

    @PatchMapping("/{id}")
    public Manager patch(@PathVariable Long id, @RequestBody JsonNode patchNode) throws IOException {
        Manager manager = managerRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity with id `%s` not found".formatted(id)));

        objectMapper.readerForUpdating(manager).readValue(patchNode);

        return managerRepository.save(manager);
    }

    @PatchMapping
    public List<Long> patchMany(@RequestParam List<Long> ids, @RequestBody JsonNode patchNode) throws IOException {
        Collection<Manager> managers = managerRepository.findAllById(ids);

        for (Manager manager : managers) {
            objectMapper.readerForUpdating(manager).readValue(patchNode);
        }

        List<Manager> resultManagers = managerRepository.saveAll(managers);
        return resultManagers.stream()
                .map(Manager::getId)
                .toList();
    }

    @DeleteMapping("/{id}")
    public Manager delete(@PathVariable Long id) {
        Manager manager = managerRepository.findById(id).orElse(null);
        if (manager != null) {
            managerRepository.delete(manager);
        }
        return manager;
    }

    @DeleteMapping
    public void deleteMany(@RequestParam List<Long> ids) {
        managerRepository.deleteAllById(ids);
    }
}
