package finance_tracker.backend.modules.demo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Tells the web app whether it is talking to the read-only public demo. */
@RestController
@RequestMapping("/api/config")
public class AppConfigController {

    private final boolean readOnly;

    public AppConfigController(@Value("${finsight.demo.read-only:false}") boolean readOnly) {
        this.readOnly = readOnly;
    }

    @GetMapping
    public Map<String, Object> getConfig() {
        return Map.of("readOnly", readOnly);
    }
}
