package org.yearup.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProfileControllerTest
{
    // Fake services, so no database is needed
    private final ProfileService profileService = mock(ProfileService.class);
    private final UserService userService = mock(UserService.class);

    // The controller is real, because it is the thing being tested
    private final ProfileController controller = new ProfileController(profileService, userService);

    // Stands in for the logged-in user
    private final Principal ron = () -> "ron";

    // Runs before every test: ron is user 4
    @BeforeEach
    public void setUpUser()
    {
        // two ways to look up the user, so the test works with either one
        when(userService.getIdByUsername("ron")).thenReturn(4);
        when(userService.getByUserName("ron")).thenReturn(new User(4, "ron", "", "ROLE_USER"));
    }

    // ---------- GET /profile ----------

    @Test
    public void getProfile_shouldReturn_theLoggedInUsersProfile()
    {
        // arrange
        Profile profile = new Profile();
        when(profileService.getByUserId(4)).thenReturn(profile);

        // act
        Profile actual = controller.getProfile(ron);

        // assert
        assertSame(profile, actual, "Because user 4 should see their own profile.");
    }

    @Test
    public void getProfile_shouldThrow_404_whenTheProfileIsMissing()
    {
        // arrange
        when(profileService.getByUserId(4)).thenReturn(null);

        // act
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controller.getProfile(ron));

        // assert
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode(), "Because user 4 has no profile.");
    }

    // ---------- PUT /profile ----------

    @Test
    public void updateProfile_shouldReturn_theUpdatedProfile()
    {
        // arrange
        Profile changes = new Profile();
        Profile updated = new Profile();
        when(profileService.getByUserId(4)).thenReturn(new Profile());
        when(profileService.update(4, changes)).thenReturn(updated);

        // act
        Profile actual = controller.updateProfile(ron, changes);

        // assert
        assertSame(updated, actual, "Because the website needs the saved version back.");
    }

    @Test
    public void updateProfile_shouldThrow_404_whenTheProfileIsMissing()
    {
        // arrange - the fake behaves like the real service when there is no profile:
        // getByUserId returns null, and update throws because of orElseThrow()
        Profile changes = new Profile();
        when(profileService.getByUserId(4)).thenReturn(null);
        when(profileService.update(4, changes)).thenThrow(new NoSuchElementException("No value present"));

        // act - fails if a NoSuchElementException gets out instead, because that would be a 500
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controller.updateProfile(ron, changes));

        // assert
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode(), "Because user 4 has no profile.");
    }
}