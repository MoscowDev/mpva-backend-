package com.mpva.user.mapper;

import com.mpva.security.Role;
import com.mpva.user.application.dto.UserResponse;
import com.mpva.user.domain.aggregate.ProfileType;
import com.mpva.user.domain.aggregate.User;
import com.mpva.user.domain.aggregate.UserProfile;
import com.mpva.user.domain.aggregate.UserStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-21T18:40:47+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.18 (Eclipse Adoptium)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public UserResponse toResponse(User user) {
        if ( user == null ) {
            return null;
        }

        String firstName = null;
        String lastName = null;
        String fullName = null;
        LocalDate dateOfBirth = null;
        String gender = null;
        String id = null;
        String email = null;
        String name = null;
        String phoneNumber = null;
        UserStatus status = null;
        Set<Role> roles = null;
        ProfileType profileType = null;
        boolean emailVerified = false;
        boolean phoneVerified = false;
        Instant lastLoginAt = null;
        Instant createdAt = null;

        firstName = userProfileFirstName( user );
        lastName = userProfileLastName( user );
        fullName = userProfileFullName( user );
        dateOfBirth = userProfileDateOfBirth( user );
        gender = userProfileGender( user );
        id = user.getId();
        email = user.getEmail();
        name = user.getName();
        phoneNumber = user.getPhoneNumber();
        status = user.getStatus();
        Set<Role> set = user.getRoles();
        if ( set != null ) {
            roles = new LinkedHashSet<Role>( set );
        }
        profileType = user.getProfileType();
        emailVerified = user.isEmailVerified();
        phoneVerified = user.isPhoneVerified();
        lastLoginAt = user.getLastLoginAt();
        createdAt = user.getCreatedAt();

        UserResponse userResponse = new UserResponse( id, email, name, phoneNumber, status, roles, profileType, firstName, lastName, fullName, dateOfBirth, gender, emailVerified, phoneVerified, lastLoginAt, createdAt );

        return userResponse;
    }

    private String userProfileFirstName(User user) {
        if ( user == null ) {
            return null;
        }
        UserProfile profile = user.getProfile();
        if ( profile == null ) {
            return null;
        }
        String firstName = profile.getFirstName();
        if ( firstName == null ) {
            return null;
        }
        return firstName;
    }

    private String userProfileLastName(User user) {
        if ( user == null ) {
            return null;
        }
        UserProfile profile = user.getProfile();
        if ( profile == null ) {
            return null;
        }
        String lastName = profile.getLastName();
        if ( lastName == null ) {
            return null;
        }
        return lastName;
    }

    private String userProfileFullName(User user) {
        if ( user == null ) {
            return null;
        }
        UserProfile profile = user.getProfile();
        if ( profile == null ) {
            return null;
        }
        String fullName = profile.getFullName();
        if ( fullName == null ) {
            return null;
        }
        return fullName;
    }

    private LocalDate userProfileDateOfBirth(User user) {
        if ( user == null ) {
            return null;
        }
        UserProfile profile = user.getProfile();
        if ( profile == null ) {
            return null;
        }
        LocalDate dateOfBirth = profile.getDateOfBirth();
        if ( dateOfBirth == null ) {
            return null;
        }
        return dateOfBirth;
    }

    private String userProfileGender(User user) {
        if ( user == null ) {
            return null;
        }
        UserProfile profile = user.getProfile();
        if ( profile == null ) {
            return null;
        }
        String gender = profile.getGender();
        if ( gender == null ) {
            return null;
        }
        return gender;
    }
}
