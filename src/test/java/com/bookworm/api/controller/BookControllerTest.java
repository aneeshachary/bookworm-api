package com.bookworm.api.controller;
import org.springframework.security.test.context.support.WithMockUser;
import com.bookworm.api.service.BookService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.bookworm.api.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.bookworm.api.security.JwtService;
import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

   // @MockBean
   @MockitoBean
private BookService bookService;
    @MockitoBean
    private JwtService jwtService;
    //JwtService jwtService;
    // private BookService bookService;
    @Test @WithMockUser(username = "testuser", roles = {"USER"})
    void listBooks_returnsOk() throws Exception {
        when(bookService.listBooks(null, null, null, null, null, null, null, 1, 20))
                .thenReturn(new com.bookworm.api.dto.BookListResponse(0, 1, 20, List.of()));

        mockMvc.perform(get("/v1/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0));
    }
}
