package org.voting.api;

import java.time.OffsetDateTime;
import java.util.List;

import org.voting.api.model.response.ElectionResponse;
import org.voting.domain.entity.ElectionStatus;
import org.voting.domain.service.ElectionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ElectionController.class)
class ElectionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ElectionService electionService;

    @Test
    void create_shouldReturnOkForValidRequest() throws Exception {
        ElectionResponse response = ElectionResponse.builder()
                .id(1L)
                .name("Best Java Framework")
                .status(ElectionStatus.DRAFT)
                .createdAt(OffsetDateTime.now())
                .options(List.of())
                .build();

        when(electionService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/elections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Best Java Framework"}
                                """))
                .andExpect(status().isCreated());
    }
}