package lt.fuelpricing.io;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ShipmentReader {

    private final ObjectMapper mapper = JsonMapper.builder()
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .build();

    public List<JsonNode> read(Path file) throws IOException {
        JsonNode root;
        try (InputStream in = Files.newInputStream(file)) {
            root = mapper.readTree(in);
        }

        if (root == null || root.isMissingNode()) {
            throw new IOException(file + " is empty");
        }
        if (!root.isArray()) {
            throw new IOException(file + " must contain a JSON array, but found " + root.getNodeType());
        }

        List<JsonNode> records = new ArrayList<>();
        root.forEach(records::add);
        return records;
    }
}
