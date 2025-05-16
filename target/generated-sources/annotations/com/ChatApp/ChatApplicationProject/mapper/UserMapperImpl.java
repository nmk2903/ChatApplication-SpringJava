package com.ChatApp.ChatApplicationProject.mapper;

import com.ChatApp.ChatApplicationProject.dto.request.UserCreateRequest;
import com.ChatApp.ChatApplicationProject.dto.request.UserUpdateRequest;
import com.ChatApp.ChatApplicationProject.dto.response.UserResponse;
import com.ChatApp.ChatApplicationProject.dto.response.UserSearchResponse;
import com.ChatApp.ChatApplicationProject.entity.Role;
import com.ChatApp.ChatApplicationProject.entity.User;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.42.0.v20250514-1000, environment: Java 21.0.7 (Eclipse Adoptium)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public User toUser(UserCreateRequest request) {
        if ( request == null ) {
            return null;
        }

        User.UserBuilder user = User.builder();

        user.fullName( request.getFullName() );
        user.password( request.getPassword() );
        user.username( request.getUsername() );

        return user.build();
    }

    @Override
    public UserResponse toUserResponse(User user) {
        if ( user == null ) {
            return null;
        }

        UserResponse.UserResponseBuilder userResponse = UserResponse.builder();

        userResponse.fullName( user.getFullName() );
        userResponse.id( user.getId() );
        Set<Role> set = user.getRoles();
        if ( set != null ) {
            userResponse.roles( new LinkedHashSet<Role>( set ) );
        }
        userResponse.status( user.getStatus() );
        userResponse.username( user.getUsername() );

        return userResponse.build();
    }

    @Override
    public UserSearchResponse toUserSearchResponse(User user) {
        if ( user == null ) {
            return null;
        }

        UserSearchResponse.UserSearchResponseBuilder userSearchResponse = UserSearchResponse.builder();

        userSearchResponse.fullName( user.getFullName() );
        userSearchResponse.id( user.getId() );
        userSearchResponse.status( user.getStatus() );
        userSearchResponse.username( user.getUsername() );

        return userSearchResponse.build();
    }

    @Override
    public void updateUser(User user, UserUpdateRequest request) {
        if ( request == null ) {
            return;
        }

        user.setFullName( request.getFullName() );
        user.setPassword( request.getPassword() );
    }
}
