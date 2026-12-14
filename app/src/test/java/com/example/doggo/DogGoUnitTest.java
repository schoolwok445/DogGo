package com.example.doggo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Test;

public class DogGoUnitTest {

    @Test
    public void postValidationWorks() {
        Post valid = new Post(
                "u1", "דניאל", "לוקה", "טיול ערב",
                "18:00", "מרכז כפר סבא", "ויצמן 100", "", "כ-8 דקות הליכה"
        );
        assertTrue(PostViewModel.isValidPost(valid));
        assertFalse(PostViewModel.isValidPost(null));

        Post missingAddress = new Post(
                "u1", "דניאל", "לוקה", "טיול ערב",
                "18:00", "מרכז כפר סבא", "", "", "כ-8 דקות הליכה"
        );
        assertFalse(PostViewModel.isValidPost(missingAddress));
    }

    @Test
    public void userValidationWorks() {
        assertNull(UserViewModel.validateUser("נועה", "0501234567", "01/01/2008", "כפר סבא", User.ROLE_OWNER));
        assertNotNull(UserViewModel.validateUser("", "0501234567", "01/01/2008", "כפר סבא", User.ROLE_OWNER));
    }

    @Test
    public void parkDistanceAndJsonNullWork() throws Exception {
        double distance = ParkDAO.calculateDistance(32.1780, 34.9076, 32.176713, 34.915026);
        assertTrue(distance > 650.0 && distance < 780.0);
        assertEquals("420 מ׳", ParkDAO.formatDistance(420.0));
        assertEquals("1.4 ק״מ", ParkDAO.formatDistance(1420.0));
        assertEquals("כ-5 דקות הליכה", ParkDAO.formatWalkTime(400.0));

        JSONObject obj = new JSONObject("{\"שם\":\"גן חורין\",\"הערות\":null}");
        assertEquals("גן חורין", ParkDAO.readString(obj, "שם"));
        assertEquals("", ParkDAO.readString(obj, "הערות"));
    }

    @Test
    public void geminiAnswerParserWorks() throws Exception {
        String sample = "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"קחו מים לכלב\"}]}}]}";
        assertEquals("קחו מים לכלב", GeminiDAO.parseAnswer(sample));
    }
}
