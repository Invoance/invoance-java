package com.invoance;

import com.invoance.internal.Json;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Byte-parity with JS {@code JSON.stringify}: no slash escaping, literal UTF-8. */
class JsonParityTest {

    @Test
    void stableStringifySortsAndPreservesUtf8AndSlashes() {
        Map<String, Object> obj = new LinkedHashMap<>();
        obj.put("b", 1);
        obj.put("a", "é/x");
        List<Object> z = new ArrayList<>();
        z.add(3);
        z.add(2);
        z.add(1);
        obj.put("z", z);

        // Reference: JSON.stringify(sortDeep(obj)) == {"a":"é/x","b":1,"z":[3,2,1]}
        assertEquals("{\"a\":\"é/x\",\"b\":1,\"z\":[3,2,1]}", Json.stableStringify(obj));
    }

    @Test
    void compactWriteDoesNotEscapeSlashOrUnicode() {
        Map<String, Object> obj = new LinkedHashMap<>();
        obj.put("path", "/a/b");
        obj.put("name", "café");
        assertEquals("{\"path\":\"/a/b\",\"name\":\"café\"}", Json.writeString(obj));
    }

    @Test
    void reserializePreservesKeyOrder() {
        String src = "{ \"z\": 1, \"a\": 2, \"m\": [true, null] }";
        assertEquals("{\"z\":1,\"a\":2,\"m\":[true,null]}",
                Json.reserializeCompactPreserveOrder(src));
    }
}
