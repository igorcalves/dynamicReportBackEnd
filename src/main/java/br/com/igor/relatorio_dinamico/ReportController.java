package br.com.igor.relatorio_dinamico;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.nio.file.*;
import java.util.*;

@RestController
@RequestMapping("/reports")
public class ReportController {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper mapper = new ObjectMapper();

    public ReportController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/{reportName}")
    public Map<String, Object> getReport(
            @PathVariable String reportName,
            @RequestParam(required = false) Map<String, String> allParams
    ) throws Exception {

        if (allParams == null) allParams = new HashMap<>();

        // Carregar manifesto
        Path manifestPath = Paths.get("src/main/resources/reports/" + reportName + ".json");
        JsonNode manifest = mapper.readTree(Files.newInputStream(manifestPath));

        // Carregar SQL
        String sqlFile = manifest.get("queryFile").asText();
        String query = Files.readString(Paths.get("src/main/resources/reports/" + sqlFile));

        NamedParameterJdbcTemplate namedJdbc = new NamedParameterJdbcTemplate(jdbcTemplate.getDataSource());
        MapSqlParameterSource paramSource = new MapSqlParameterSource();

        if (manifest.has("params")) {
            for (JsonNode param : manifest.get("params")) {
                String name = param.get("name").asText();
                if (allParams.containsKey(name)) {
                    paramSource.addValue(name, allParams.get(name));
                }
            }
        }

        List<Map<String, Object>> rows = namedJdbc.queryForList(query, paramSource);

        Map<String, Object> response = new HashMap<>();
        response.put("columns", manifest.get("output").get("columns"));
        response.put("data", rows);

        return response;
    }
}
