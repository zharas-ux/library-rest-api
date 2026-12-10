package kz.student.library.controller;

import kz.student.library.dto.ReaderRequest;
import kz.student.library.entity.Reader;
import kz.student.library.service.LibraryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReaderController.class)
class ReaderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LibraryService service;

    @Test
    void createReaderReturns201() throws Exception {
        Reader reader = new Reader();
        reader.setId(1L);
        reader.setFullName("Test Reader");
        reader.setEmail("test@example.com");
        reader.setPhone("123456789");

        when(service.createReader(any(ReaderRequest.class)))
                .thenReturn(reader);

        mockMvc.perform(post("/api/readers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        new ReaderRequest(
                                "Test Reader",
                                "test@example.com",
                                "123456789"
                        )
                )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    void createReaderReturns400WhenEmailIsInvalid() throws Exception {

        mockMvc.perform(post("/api/readers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "fullName": "Test Reader",
                      "email": "wrong-email",
                      "phone": "123456789"
                    }
                    """))
                .andExpect(status().isBadRequest());

        verify(service, never()).createReader(any(ReaderRequest.class));
    }
}