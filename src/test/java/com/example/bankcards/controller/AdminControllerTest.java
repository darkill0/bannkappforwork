package com.example.bankcards.controller;

import com.example.bankcards.config.JwtService;
import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.CreateOrUpdateCardDto;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
public class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CardService cardService;

    @MockBean
    private UserService userService;

    @BeforeEach
    public void setup() {
        Mockito.reset(cardService, userService);
    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    public void updateUser_ShouldReturnSuccessMessage() throws Exception {
        when(userService.updateUser(any(UserDto.class))).thenReturn("Пользователь обновлён");

        String jsonRequest = "{\"id\":1,\"username\":\"admin\",\"password\":null,\"roles\":[null]}";

        mockMvc.perform(put("/api/admin/users/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string("Пользователь обновлён"));
    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    public void transferMoney_ShouldReturnTrue() throws Exception {
        when(cardService.transferMoneyFromCardToCard(
                anyLong(), anyLong(), anyLong(), anyLong()
        )).thenReturn(true);

        mockMvc.perform(post("/api/admin/transfer")
                        .param("userId", "1")
                        .param("firstCardId", "1")
                        .param("secondCardId", "2")
                        .param("amount", "100")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    public void activateCard_ShouldReturnTrue() throws Exception {
        when(cardService.activateCard(1L)).thenReturn(true);

        mockMvc.perform(post("/api/admin/activate/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    public void deleteCardById_ShouldReturnTrue() throws Exception {
        when(cardService.deleteCardById(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/admin/cards/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    public void registerUser_ShouldReturnSuccessMessage() throws Exception {
        when(userService.registerUser(any())).thenReturn("Пользователь зарегистрирован");

        String jsonRequest = "{\"username\":\"newuser\",\"password\":\"pass123\"}";

        mockMvc.perform(post("/api/admin/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string("Пользователь зарегистрирован"));
    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    public void deleteUser_ShouldReturnSuccessMessage() throws Exception {
        when(userService.deleteUser(1L)).thenReturn("Пользователь удалён");

        mockMvc.perform(delete("/api/admin/users/delete/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string("Пользователь удалён"));
    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    public void getUserById_ShouldReturnUserDto() throws Exception {
        UserDto userDto = new UserDto();
        userDto.setId(1L);
        userDto.setUsername("admin");
        when(userService.getUser(any(UserDto.class))).thenReturn(userDto);

        mockMvc.perform(get("/api/admin/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("admin"));
    }



    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    public void addCard_ShouldReturnTrue() throws Exception {
        when(cardService.addCard(any(CreateOrUpdateCardDto.class))).thenReturn(true);

        String jsonRequest = "{\"ownerId\":1,\"cardNumber\":\"1234-5678-9012-3456\"}";

        mockMvc.perform(post("/api/admin/cards/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    public void getCardById_ShouldReturnCardDto() throws Exception {
        var cardDto = new CardDto();
        cardDto.setCardId(1L);
        cardDto.cardNumber = "1234-5678-9012-3456";

        when(cardService.getCardById(1L)).thenReturn(cardDto);

        mockMvc.perform(get("/api/admin/cards/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cardId").value(1))
                .andExpect(jsonPath("$.cardNumber").value("1234-5678-9012-3456"));
    }
}
