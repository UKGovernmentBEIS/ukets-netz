package uk.gov.netz.api.common.config.jackson;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CustomStringDeserializerTest {

    private final CustomStringDeserializer deserializer = new CustomStringDeserializer();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private DeserializationContext ctxt;

    @BeforeEach
    void setUp() {
        ctxt = objectMapper.getDeserializationContext();
    }

    @Test
    void deserialize_removesControlAndNoncharacters() throws Exception {
        JsonParser parser = objectMapper.getFactory()
                .createParser("\"Main\\u0001 engine\\uFDD0\\uFFFE\\uFFFF\"");
        parser.nextToken();

        assertThat(deserializer.deserialize(parser, ctxt)).isEqualTo("Main engine");
    }

    @Test
    void deserialize_removesNoncharactersInFdd0ToFdefRange() throws Exception {
        JsonParser parser = objectMapper.getFactory()
                .createParser("\"a\\uFDD0b\\uFDEFc\"");
        parser.nextToken();

        assertThat(deserializer.deserialize(parser, ctxt)).isEqualTo("abc");
    }

    @Test
    void deserialize_removesSpecialsBlockNoncharacters() throws Exception {
        JsonParser parser = objectMapper.getFactory()
                .createParser("\"a\\uFFFEb\\uFFFFc\"");
        parser.nextToken();

        assertThat(deserializer.deserialize(parser, ctxt)).isEqualTo("abc");
    }

    @Test
    void deserialize_removesSupplementaryPlaneNoncharacters() throws Exception {
        String input = "ab" + new String(Character.toChars(0x1FFFE)) + "c"
                + new String(Character.toChars(0x1FFFF));
        JsonParser parser = objectMapper.getFactory().createParser(objectMapper.writeValueAsString(input));
        parser.nextToken();

        assertThat(deserializer.deserialize(parser, ctxt)).isEqualTo("abc");
    }

    @Test
    void deserialize_keepsTabAndLf() throws Exception {
        JsonParser parser = objectMapper.getFactory().createParser("\"ok\\tline\\nkeep\"");
        parser.nextToken();

        assertThat(deserializer.deserialize(parser, ctxt)).isEqualTo("ok\tline\nkeep");
    }

    @Test
    void deserialize_keepsReplacementChar() throws Exception {
        JsonParser parser = objectMapper.getFactory().createParser("\"bad\\uFFFDchar\"");
        parser.nextToken();

        assertThat(deserializer.deserialize(parser, ctxt)).isEqualTo("bad\uFFFDchar");
    }
}
