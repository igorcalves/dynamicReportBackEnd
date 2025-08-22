package br.com.igor.relatorio_dinamico;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.*;

import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/manifests")
public class ManifestController {

    private final ObjectMapper mapper = new ObjectMapper();
    private final Path reportsDir = Paths.get("src/main/resources/reports");

    @GetMapping
    public List<Map<String, String>> listManifests() throws Exception {
        if (!Files.exists(reportsDir)) return Collections.emptyList();

        return Files.list(reportsDir)
                .filter(p -> p.toString().endsWith(".json"))
                .map(p -> {
                    try {
                        JsonNode manifest = mapper.readTree(Files.newInputStream(p));
                        Map<String, String> m = new HashMap<>();
                        m.put("name", manifest.get("name").asText());
                        m.put("path", p.getFileName().toString().replace(".json", ""));
                        return m;
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @GetMapping("/{name}")
    public Map<String, Object> getManifest(@PathVariable String name) throws Exception {
        Path file = reportsDir.resolve(name + ".json");
        if (!Files.exists(file)) throw new RuntimeException("Manifesto não encontrado");
        return mapper.readValue(Files.newInputStream(file), Map.class);
    }

}
