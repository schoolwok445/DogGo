package com.example.doggo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.doggo.dao.DogParkDAO;
import com.example.doggo.dao.GeminiDAO;

import org.json.JSONObject;
import org.junit.Test;

public class ApiLogicTest {

    @Test
    public void haversineDistanceMatchesKnownKfarSabaDistance() {
        double distance = DogParkDAO.calculateDistanceMeters(
                32.1780, 34.9076,
                32.176713, 34.915026
        );
        assertTrue(distance > 650.0 && distance < 780.0);
    }

    @Test
    public void formatDistanceAndWalkingEtaInHebrew() {
        assertEquals("420 מ׳", DogParkDAO.formatDistanceHebrew(420.0));
        assertEquals("1.4 ק״מ", DogParkDAO.formatDistanceHebrew(1420.0));
        assertEquals("כ-5 דקות הליכה", DogParkDAO.formatWalkingEtaHebrew(400.0));
        assertEquals("כדקת הליכה", DogParkDAO.formatWalkingEtaHebrew(50.0));
    }

    @Test
    public void parseGeminiTextExtractsFirstCandidateText() throws Exception {
        String sampleJson = "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"קחו מים לכלב בטיול חם\"}]}}]}";
        assertEquals("קחו מים לכלב בטיול חם", GeminiDAO.parseGeminiText(sampleJson));
    }

    @Test
    public void readJsonStringHandlesJsonNullWithoutLiteralNull() throws Exception {
        JSONObject obj = new JSONObject("{\"שם\":\"גן חורין\",\"הערות\":null}");
        assertEquals("גן חורין", DogParkDAO.readJsonString(obj, "שם"));
        assertEquals("", DogParkDAO.readJsonString(obj, "הערות"));
        assertEquals("", DogParkDAO.readJsonString(obj, "חסר"));
    }
}
