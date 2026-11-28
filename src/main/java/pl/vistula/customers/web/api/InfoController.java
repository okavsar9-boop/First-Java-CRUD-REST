package pl.vistula.customers.web.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import pl.vistula.customers.config.AppInfoProperties;

/** GET /api/info - public application information (no authentication is configured). */
@RestController
@RequestMapping("/api/info")
@Tag(name = "Info", description = "Application information")
public class InfoController {

    /** JSON shape required by the assignment. */
    public record InfoResponse(String studentId, String applicationName, String version) {
    }

    private final AppInfoProperties info;

    public InfoController(AppInfoProperties info) {
        this.info = info;
    }

    @GetMapping
    @Operation(summary = "Student id, application name and version")
    public InfoResponse info() {
        return new InfoResponse(info.studentId(), info.name(), info.version());
    }
}
