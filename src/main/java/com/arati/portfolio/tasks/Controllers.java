package com.arati.portfolio.tasks;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;
@RestController
@RequestMapping("/api/auth")
class AuthController {
    record AuthRequest(@Email @NotBlank String email, @Size(min = 6) String password) {}
    private final AuthService auth;
    AuthController(AuthService auth) { this.auth = auth; }
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    Map<String, String> register(@Valid @RequestBody AuthRequest req) {
        auth.register(req.email(), req.password());
        return Map.of("email", req.email());
    }
    @PostMapping("/login")
    Map<String, String> login(@Valid @RequestBody AuthRequest req) {
        return Map.of("token", auth.login(req.email(), req.password()));
    }
    @ExceptionHandler({IllegalStateException.class, IllegalArgumentException.class})
    ResponseEntity<Map<String, String>> bad(RuntimeException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}
@RestController
@RequestMapping("/api/tasks")
class TaskController {
    record TaskRequest(@NotBlank String title, @Size(max = 1000) String description, Task.Status status) {}
    record TaskResponse(Long id, String title, String description, Task.Status status, Instant createdAt) {
        static TaskResponse from(Task t) {
            return new TaskResponse(t.getId(), t.getTitle(), t.getDescription(), t.getStatus(), t.getCreatedAt());
        }
    }
    private final TaskRepository tasks;
    TaskController(TaskRepository tasks) { this.tasks = tasks; }
    private String owner(HttpServletRequest req) { return (String) req.getAttribute("ownerEmail"); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    TaskResponse create(HttpServletRequest req, @Valid @RequestBody TaskRequest body) {
        return TaskResponse.from(tasks.save(new Task(owner(req), body.title(), body.description())));
    }
    @GetMapping
    Page<TaskResponse> list(HttpServletRequest req,
                            @RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "10") int size) {
        return tasks.findByOwnerEmail(owner(req), PageRequest.of(page, Math.min(size, 100), Sort.by("createdAt").descending()))
            .map(TaskResponse::from);
    }
    @PutMapping("/{id}")
    ResponseEntity<TaskResponse> update(HttpServletRequest req, @PathVariable Long id, @RequestBody TaskRequest body) {
        return tasks.findByIdAndOwnerEmail(id, owner(req)).map(t -> {
            t.update(body.title(), body.description(), body.status());
            return ResponseEntity.ok(TaskResponse.from(tasks.save(t)));
        }).orElse(ResponseEntity.notFound().build());
    }
    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(HttpServletRequest req, @PathVariable Long id) {
        return tasks.findByIdAndOwnerEmail(id, owner(req)).map(t -> {
            tasks.delete(t); return ResponseEntity.noContent().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
