package com.ysmef.geomodel.model;

import com.google.gson.JsonParser;
import com.ysmef.geomodel.YSMGeoModel;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.HexFormat;
import java.util.TreeMap;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.*;

/** Compare every TLM 1.5.3 binding with the pre-extraction GEO 1.1.2 output. */
class TlmBipedParityTest {
    @Test
    void builtInModelsKeepTheirBakedJointsAndDirectMappingFlags() throws Exception {
        var rows = new TreeMap<String, String>();
        int count = 0;
        try (var jar = new ZipFile("libs/touhoulittlemaid-1.5.3.jar")) {
            for (var entry : Collections.list(jar.entries())) {
                String manifest = entry.getName();
                if (!manifest.endsWith("/maid_model.json")) continue;
                String base = manifest.substring(0, manifest.lastIndexOf("/assets/")) + "/assets/";
                var models = JsonParser.parseString(read(jar, manifest)).getAsJsonObject().getAsJsonArray("model_list");
                for (var element : models) {
                    var row = element.getAsJsonObject();
                    String id = row.get("model_id").getAsString();
                    String[] parts = id.split(":", 2);
                    String location = row.has("model") ? row.get("model").getAsString()
                            : parts[0] + ":models/entity/" + parts[1] + ".json";
                    String source = read(jar, base + location.replace(':', '/'));
                    var model = row.has("is_gecko") && row.get("is_gecko").getAsBoolean()
                            ? YSMGeoModel.parse(source) : TlmGeoModelParser.parse(source);
                    assertNotNull(model, id);
                    count++;
                    for (var bone : model.bonesByName.values()) {
                        String key = id + "\t" + bone.name;
                        int joint = YSMJointMapper.resolveJointId(bone, model);
                        assertNull(rows.put(key, joint + "\t" + YSMJointMapper.isDirectlyMapped(bone)), key);
                    }
                }
            }
        }
        assertEquals(234, count);
        assertEquals(22207, rows.size());
        var hash = MessageDigest.getInstance("SHA-256");
        rows.forEach((key, value) -> hash.update((key + "\t" + value + "\n").getBytes(StandardCharsets.UTF_8)));
        assertEquals("e060e163ddabbab6400a6fc45f1493f4b8ae3f68f18984a30df318689cb88fea", HexFormat.of().formatHex(hash.digest()));
    }

    private static String read(ZipFile jar, String path) throws IOException {
        var entry = jar.getEntry(path);
        assertNotNull(entry, path);
        try (var in = jar.getInputStream(entry)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
