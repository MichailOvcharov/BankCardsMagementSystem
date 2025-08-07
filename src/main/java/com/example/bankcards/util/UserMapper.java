package com.example.bankcards.util;

import com.example.bankcards.dto.UserDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.stream.Collectors;

public class UserMapper {

    public static UserDTO toDto(User user) {
        if (user == null) {
            return null;
        }

        return UserDTO.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .createdAt(user.getCreatedAt())
                .cardIds(mapCardsToCardIds(user.getCards()))
                .build();
    }

    public static User toEntity(UserDTO userDTO) {
        if (userDTO == null) {
            return null;
        }

        return User.builder()
                .id(userDTO.getId())
                .fullName(userDTO.getFullName())
                .createdAt(userDTO.getCreatedAt())
                .build();
    }

    private static List<Long> mapCardsToCardIds(List<Card> cards) {
        if (cards == null) {
            return null;
        }

        return cards.stream()
                .map(Card::getId)
                .collect(Collectors.toList());
    }

    public static List<UserDTO> toDtoList(List<User> users) {
        return users.stream()
                .map(UserMapper::toDto)
                .collect(Collectors.toList());
    }

    public static Page<UserDTO> toDtoPage(Page<User> userPage) {
        return userPage.map(UserMapper::toDto);
    }
}
