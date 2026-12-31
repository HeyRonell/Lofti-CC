package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("profile")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ProfileController {

    private ProfileService profileService;
    private UserService userService;

    public ProfileController(ProfileService profileService, UserService userService) {
        this.profileService = profileService;
        this.userService = userService;
    }

    @GetMapping
    public Profile getProfile(Principal principal) {

        Profile profile = profileService.getByUserId(getUserId(principal));

        if (profile == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile could not be found.");
        }

        return profile;
    }

    @PutMapping
    @PreAuthorize("isAuthenticated()")
    public Profile updateProfile(Principal principal, @RequestBody Profile changes) {

        int userId = getUserId(principal);

        if (profileService.getByUserId(userId) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "profile could not be found.");
        }

        return profileService.update(userId, changes);
    }

    // finds the logged-in user's ID
    private int getUserId(Principal principal)
    {
        String userName = principal.getName(); // the token tells us who is logged in
        User user = userService.getByUserName(userName); // look up the rest of their account
        return user.getId();
    }


}
