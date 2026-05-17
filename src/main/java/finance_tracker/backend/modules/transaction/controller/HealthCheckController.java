package finance_tracker.backend.modules.transaction.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class HealthCheckController {

    @GetMapping("/")
    public String hello() {
        return "Backend is working!";
    }

    @GetMapping("/health")
    public String health() {
        return "Server is running!";
    }
}
