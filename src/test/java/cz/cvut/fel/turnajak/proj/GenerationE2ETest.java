package cz.cvut.fel.turnajak.proj;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class GenerationE2ETest {

    @Autowired MockMvc mockMvc;

    private byte[] sampleYaml() {
        String yaml = """
            entities:
              - name: Product
                fields:
                  - name: id
                    type: Long
                  - name: name
                    type: String
                context:
                  security: true
                  audit: true
                  roles:
                    get: [USER, ADMIN]
                    post: [ADMIN]
                    put: [ADMIN]
                    delete: [ADMIN]
            """;
        return yaml.getBytes();
    }

    @Test
    @WithMockUser(username = "tester", roles = {"ADMIN","USER"})
    void endToEnd_validate_then_generate_outputs() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "model.yaml", "application/x-yaml", sampleYaml()
        );

        // VALIDATE
        mockMvc.perform(multipart("/api/generator/validate")
                        .file(file)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.issues").isArray())
                .andExpect(jsonPath("$.issues.length()").value(0));

        // GENERATE
        Path out = Files.createTempDirectory("junit-");
        mockMvc.perform(multipart("/api/generator/upload")
                        .file(file)
                        .param("outputDir", out.toString())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.entity").value("generateAll"))
                .andExpect(jsonPath("$.decisions").isArray())
                .andExpect(jsonPath("$.decisions.length()").value(greaterThanOrEqualTo(1)));
    }
}
