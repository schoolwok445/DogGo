package com.example.doggo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.doggo.models.DogPark;
import com.example.doggo.models.UserProfile;
import com.example.doggo.models.WalkPost;
import com.example.doggo.models.WalkRequest;

import org.junit.Test;

public class ModelsTest {

    @Test
    public void walkPostDefaultConstructorAndSettersWork() {
        WalkPost post = new WalkPost();
        assertNull(post.getId());
        post.setId("post1");
        post.setOwnerUid("uid1");
        post.setOwnerName("דניאל כהן");
        post.setDogName("לוקה");
        post.setTitle("טיול ערב קצר");
        post.setWalkTime("18:30 (30 דקות)");
        post.setGeneralArea("צפון הישן");
        post.setExactAddress("דיזנגוף 120 דירה 4");
        post.setNotes("כלב ידידותי");
        post.setEstimatedEta("כ-8 דקות הליכה");

        assertEquals("post1", post.getId());
        assertEquals("uid1", post.getOwnerUid());
        assertEquals("דניאל כהן", post.getOwnerName());
        assertEquals("לוקה", post.getDogName());
        assertEquals("טיול ערב קצר", post.getTitle());
        assertEquals("18:30 (30 דקות)", post.getWalkTime());
        assertEquals("צפון הישן", post.getGeneralArea());
        assertEquals("דיזנגוף 120 דירה 4", post.getExactAddress());
        assertEquals("כלב ידידותי", post.getNotes());
        assertEquals("כ-8 דקות הליכה", post.getEstimatedEta());
    }

    @Test
    public void userProfileDefaultConstructorAndFieldsWork() {
        UserProfile empty = new UserProfile();
        assertNull(empty.getUid());

        UserProfile profile = new UserProfile(
                "uid2",
                "נועה לוי",
                "0501234567",
                "12/04/2008",
                "פלורנטין",
                UserProfile.ROLE_BOTH
        );
        assertEquals("uid2", profile.getUid());
        assertEquals("נועה לוי", profile.getFullName());
        assertEquals("0501234567", profile.getPhone());
        assertEquals("12/04/2008", profile.getDateOfBirth());
        assertEquals("פלורנטין", profile.getGeneralArea());
        assertEquals(UserProfile.ROLE_BOTH, profile.getRole());
    }

    @Test
    public void walkRequestStatusCanTransitionToApproved() {
        WalkRequest request = new WalkRequest(
                "req1",
                "מאיה דוד",
                "טיול צהריים עם מקס",
                "רמת אביב",
                "ברודצקי 14 דירה 7",
                "כ-6 דקות הליכה",
                WalkRequest.STATUS_PENDING
        );
        assertEquals(WalkRequest.STATUS_PENDING, request.getStatus());
        request.setStatus(WalkRequest.STATUS_APPROVED);
        assertEquals(WalkRequest.STATUS_APPROVED, request.getStatus());
    }

    @Test
    public void dogParkExposesFields() {
        DogPark park = new DogPark("גינת מאיר", "מרכז העיר", "350 מ׳", "מגודרת, ברזייה, הצללה");
        assertEquals("גינת מאיר", park.getName());
        assertEquals("מרכז העיר", park.getNeighborhood());
        assertEquals("350 מ׳", park.getDistanceLabel());
        assertEquals("מגודרת, ברזייה, הצללה", park.getFeatures());
    }
}
