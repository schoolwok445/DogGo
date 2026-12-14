package com.example.doggo;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.doggo.models.UserProfile;
import com.example.doggo.models.WalkPost;
import com.example.doggo.viewmodels.UserViewModel;
import com.example.doggo.viewmodels.WalkPostsViewModel;

import org.junit.Test;

public class ViewModelValidationTest {

    @Test
    public void isValidPostAcceptsCompletePost() {
        WalkPost post = new WalkPost(
                "uid1",
                "דניאל כהן",
                "לוקה",
                "טיול ערב",
                "18:00 (30 דקות)",
                "צפון הישן",
                "דיזנגוף 100 דירה 3",
                "אוהב כלבים",
                "כ-8 דקות הליכה"
        );
        assertTrue(WalkPostsViewModel.isValidPost(post));
    }

    @Test
    public void isValidPostRejectsNullOrMissingRequiredFields() {
        assertFalse(WalkPostsViewModel.isValidPost(null));

        WalkPost missingAddress = new WalkPost(
                "uid1",
                "דניאל",
                "לוקה",
                "טיול",
                "18:00",
                "צפון הישן",
                "   ",
                "",
                "כ-8 דקות הליכה"
        );
        assertFalse(WalkPostsViewModel.isValidPost(missingAddress));

        WalkPost missingArea = new WalkPost(
                "uid1",
                "דניאל",
                "לוקה",
                "טיול",
                "18:00",
                "",
                "דיזנגוף 100",
                "",
                "כ-8 דקות הליכה"
        );
        assertFalse(WalkPostsViewModel.isValidPost(missingArea));
    }

    @Test
    public void validateProfileFieldsAcceptsValidProfile() {
        String error = UserViewModel.validateProfileFields(
                "נועה לוי",
                "0501234567",
                "15/06/2008",
                "פלורנטין",
                UserProfile.ROLE_OWNER
        );
        assertNull(error);
    }

    @Test
    public void validateProfileFieldsRejectsMissingData() {
        assertNotNull(UserViewModel.validateProfileFields(
                "",
                "0501234567",
                "15/06/2008",
                "פלורנטין",
                UserProfile.ROLE_OWNER
        ));
        assertNotNull(UserViewModel.validateProfileFields(
                "נועה לוי",
                "0501234567",
                "15/06/2008",
                "פלורנטין",
                ""
        ));
    }
}
