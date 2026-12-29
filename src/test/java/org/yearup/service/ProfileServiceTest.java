package org.yearup.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProfileServiceTest
{
    // The repository is fake, so no database is needed
    private final ProfileRepository profileRepository = mock(ProfileRepository.class);

    // The service is real, because it is the thing being tested
    private final ProfileService profileService = new ProfileService(profileRepository);

    // The profile that is "in the database" for user 4.
    // Every value is different, so copying the wrong field is always noticed.
    private final Profile existing = new Profile(4, "Old First", "Old Last", "555-000-0000", "old@email.com",
            "1 Old Street", "Old City", "OC", "00000");

    // Runs before every test: user 4 has a profile, and save() hands back whatever it is given
    @BeforeEach
    public void setUpProfile()
    {
        when(profileRepository.findById(4)).thenReturn(Optional.of(existing));
        when(profileRepository.save(any(Profile.class))).thenAnswer(call -> call.getArgument(0));
    }

    // ---------- create ----------

    @Test
    public void create_shouldSave_theNewProfile()
    {
        // arrange - registering makes a blank profile that only has a user ID
        Profile blank = new Profile();
        blank.setUserId(7);

        // act
        Profile actual = profileService.create(blank);

        // assert
        verify(profileRepository).save(blank);
        assertEquals(7, actual.getUserId(), "Because the profile must stay linked to the new user.");
    }

    // ---------- getByUserId ----------

    @Test
    public void getByUserId_shouldReturn_theProfile_whenItExists()
    {
        // act
        Profile actual = profileService.getByUserId(4);

        // assert
        assertSame(existing, actual, "Because user 4 has a profile.");
    }

    // Runs once for each number: a missing user, zero, and the -1 that
    // UserService.getIdByUsername() returns when a username isn't found
    @ParameterizedTest
    @ValueSource(ints = {9999, 0, -1})
    public void getByUserId_shouldReturn_null_whenThereIsNoProfile(int userId)
    {
        // arrange
        when(profileRepository.findById(userId)).thenReturn(Optional.empty());

        // act
        Profile actual = profileService.getByUserId(userId);

        // assert - the controller turns this null into a 404
        assertNull(actual, "Because user " + userId + " has no profile.");
    }

    // ---------- update ----------

    // Risk: a field is forgotten or copied into the wrong place (like the stock bug)
    @Test
    public void update_shouldSave_allEightFields()
    {
        // arrange
        Profile changes = new Profile(4, "Test", "User", "555-123-4567", "test@email.com",
                "123 Main St", "Richmond", "CA", "94801");

        // act
        Profile actual = profileService.update(4, changes);

        // assert
        assertEquals("Test", actual.getFirstName());
        assertEquals("User", actual.getLastName());
        assertEquals("555-123-4567", actual.getPhone());
        assertEquals("test@email.com", actual.getEmail());
        assertEquals("123 Main St", actual.getAddress());
        assertEquals("Richmond", actual.getCity());
        assertEquals("CA", actual.getState());
        assertEquals("94801", actual.getZip());

        // confirms that the row from the database was saved, not the request object
        verify(profileRepository).save(existing);
    }

    // Risk: someone puts another user's ID in the body to overwrite that user's profile
    @Test
    public void update_shouldIgnore_theUserIdInTheBody()
    {
        // arrange - the logged-in user is 4, but the body claims to be user 1
        Profile changes = new Profile(1, "Sneaky", "", "", "", "", "", "", "");

        // act
        Profile actual = profileService.update(4, changes);

        // assert
        assertEquals(4, actual.getUserId(), "Because the ID should come from the login, never from the body.");
        verify(profileRepository, never()).findById(1);
    }

    // Risk: real names and unusual text get changed or rejected
    @ParameterizedTest
    @ValueSource(strings = {"O'Brien", "María José", "Anne-Marie", "李", "x'); DROP TABLE profiles; --"})
    public void update_shouldKeep_unusualTextExactlyAsTyped(String lastName)
    {
        // arrange
        Profile changes = new Profile();
        changes.setLastName(lastName);

        // act
        Profile actual = profileService.update(4, changes);

        // assert
        assertEquals(lastName, actual.getLastName(), "Because the service should not change what the user typed.");
    }

    // Risk: a user can't remove a detail they no longer want to share
    @Test
    public void update_shouldAllow_aFieldToBeCleared()
    {
        // arrange - a new Profile starts with every field as ""
        Profile changes = new Profile();
        changes.setFirstName("Test");

        // act
        Profile actual = profileService.update(4, changes);

        // assert - PUT replaces the whole profile, so anything left blank is cleared
        assertEquals("Test", actual.getFirstName(), "Because the first name was sent.");
        assertEquals("", actual.getPhone(), "Because a blank phone should clear the old one.");
    }

    // Risk: updating a user with no profile quietly creates one or saves bad data
    @Test
    public void update_shouldThrow_andSaveNothing_whenThereIsNoProfile()
    {
        // arrange
        when(profileRepository.findById(9999)).thenReturn(Optional.empty());

        // act + assert - orElseThrow() throws this exception
        assertThrows(NoSuchElementException.class, () -> profileService.update(9999, new Profile()));
        verify(profileRepository, never()).save(any());
    }
}
