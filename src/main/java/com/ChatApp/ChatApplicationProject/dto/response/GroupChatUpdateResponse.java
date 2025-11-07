package com.ChatApp.ChatApplicationProject.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class GroupChatUpdateResponse {
    String id;
    String name;
    //https://stackoverflow.com/questions/32270422/jackson-renames-primitive-boolean-field-by-removing-is/58999529
    @JsonProperty("isGroup")
    boolean group;
    LocalDateTime createdDate;
    List<UserSearchResponse> members;
}
