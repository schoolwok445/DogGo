package com.example.doggo.dao;

import android.os.Handler;
import android.os.Looper;

import com.example.doggo.callbacks.DataCallback;
import com.example.doggo.models.DogPark;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DogParkDAO {

    public static final double KFAR_SABA_CENTER_LAT = 32.1780;
    public static final double KFAR_SABA_CENTER_LNG = 34.9076;

    private static final double EARTH_RADIUS_METERS = 6371000.0;
    private static final double WALKING_METERS_PER_MINUTE = 80.0;

    private static final String DOG_GARDENS_API_URL =
            "https://kfar-saba.datacity.org.il/api/3/action/datastore_search?resource_id=ab58d244-6ea7-4d90-80f5-134a53b575ec&limit=100";

    private static final String PARKS_GEOJSON_URL =
            "https://kfar-saba.datacity.org.il/dataset/d654b5b2-b828-4da4-b940-3be535cf0d0d/resource/e4d19c99-08d9-48f2-b6ed-dfc1e7728ccd/download/data.geojson";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private static final class GeoPoint {
        final String parkName;
        final String street;
        final String neighborhood;
        final double lat;
        final double lng;

        GeoPoint(String parkName, String street, String neighborhood, double lat, double lng) {
            this.parkName = parkName;
            this.street = street;
            this.neighborhood = neighborhood;
            this.lat = lat;
            this.lng = lng;
        }
    }

    public void getKfarSabaDogParks(
            double userLat,
            double userLng,
            DataCallback<List<DogPark>> callback) {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    String dogParksJson = fetchUrl(DOG_GARDENS_API_URL);
                    List<GeoPoint> geoPoints = fetchGeoPointsSafely();
                    List<DogPark> parsed = parseDogParks(dogParksJson, geoPoints, userLat, userLng);
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onSuccess(parsed);
                        }
                    });
                } catch (Exception e) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onError(e);
                        }
                    });
                }
            }
        });
    }

    private List<GeoPoint> fetchGeoPointsSafely() {
        List<GeoPoint> points = new ArrayList<>();
        try {
            String geoJson = fetchUrl(PARKS_GEOJSON_URL);
            JSONObject root = new JSONObject(geoJson);
            JSONArray features = root.optJSONArray("features");
            if (features == null) {
                return points;
            }
            for (int i = 0; i < features.length(); i++) {
                JSONObject feature = features.optJSONObject(i);
                if (feature == null) {
                    continue;
                }
                JSONObject geometry = feature.optJSONObject("geometry");
                JSONObject props = feature.optJSONObject("properties");
                if (geometry == null || props == null) {
                    continue;
                }
                JSONArray coords = geometry.optJSONArray("coordinates");
                if (coords == null || coords.length() < 2) {
                    continue;
                }
                double lng = coords.optDouble(0, 0.0);
                double lat = coords.optDouble(1, 0.0);
                if (lat == 0.0 || lng == 0.0) {
                    continue;
                }
                String parkName = readJsonString(props, "שם הגן");
                String street = readJsonString(props, "רחוב");
                String neighborhood = readJsonString(props, "שכונה");
                points.add(new GeoPoint(parkName, street, neighborhood, lat, lng));
            }
        } catch (Exception ignored) {
        }
        return points;
    }

    private List<DogPark> parseDogParks(
            String json,
            List<GeoPoint> geoPoints,
            double userLat,
            double userLng) throws Exception {
        JSONObject root = new JSONObject(json);
        if (!root.optBoolean("success", false)) {
            throw new Exception("שגיאה בקבלת נתוני גינות הכלבים מעיריית כפר סבא");
        }
        JSONObject result = root.getJSONObject("result");
        JSONArray records = result.getJSONArray("records");

        Map<String, double[]> fallbackCoords = buildKfarSabaFallbackCoordinates();
        List<DogPark> list = new ArrayList<>();

        for (int i = 0; i < records.length(); i++) {
            JSONObject rec = records.getJSONObject(i);
            String name = readJsonString(rec, "שם");
            String address = readJsonString(rec, "כתובת");
            String notes = readJsonString(rec, "הערות");

            if (name.isEmpty()) {
                continue;
            }

            GeoPoint matched = matchGeoPoint(name, address, geoPoints);
            double lat;
            double lng;
            String neighborhood = "כפר סבא";

            double[] overrideCoord = findFallbackCoordinate(name, address, fallbackCoords);
            if (matched != null && overrideCoord == null) {
                lat = matched.lat;
                lng = matched.lng;
                if (!matched.neighborhood.isEmpty()) {
                    neighborhood = matched.neighborhood + ", כפר סבא";
                }
            } else if (overrideCoord != null) {
                lat = overrideCoord[0];
                lng = overrideCoord[1];
                if (matched != null && !matched.neighborhood.isEmpty()) {
                    neighborhood = matched.neighborhood + ", כפר סבא";
                }
            } else {
                lat = KFAR_SABA_CENTER_LAT;
                lng = KFAR_SABA_CENTER_LNG;
            }

            double distanceMeters = calculateDistanceMeters(
                    userLat, userLng, lat, lng);
            String distanceLabel = formatDistanceHebrew(distanceMeters);
            String walkingEta = formatWalkingEtaHebrew(distanceMeters);
            String features = notes.isEmpty() ? "גינת כלבים עירונית — כפר סבא" : notes;

            list.add(new DogPark(
                    name,
                    neighborhood,
                    address,
                    distanceLabel,
                    walkingEta,
                    features,
                    lat,
                    lng,
                    distanceMeters
            ));
        }

        Collections.sort(list, new Comparator<DogPark>() {
            @Override
            public int compare(DogPark a, DogPark b) {
                return Double.compare(a.getDistanceMeters(), b.getDistanceMeters());
            }
        });

        return list;
    }

    private GeoPoint matchGeoPoint(String name, String address, List<GeoPoint> geoPoints) {
        for (GeoPoint gp : geoPoints) {
            if (!gp.parkName.isEmpty()
                    && (gp.parkName.contains(name) || name.contains(gp.parkName))) {
                return gp;
            }
        }
        for (GeoPoint gp : geoPoints) {
            if (!gp.street.isEmpty() && gp.street.length() >= 3 && address.contains(gp.street)) {
                return gp;
            }
        }
        return null;
    }

    private double[] findFallbackCoordinate(
            String name,
            String address,
            Map<String, double[]> map) {
        String combined = name + " " + address;
        for (Map.Entry<String, double[]> entry : map.entrySet()) {
            if (combined.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    private Map<String, double[]> buildKfarSabaFallbackCoordinates() {
        Map<String, double[]> coords = new HashMap<>();
        coords.put("עמק איילון", new double[]{32.1794015, 34.9312391});
        coords.put("אנגל", new double[]{32.1970976, 34.8967970});
        coords.put("דוד זהבי", new double[]{32.1854186, 34.8914694});
        coords.put("עמק חרוד", new double[]{32.1794804, 34.9356157});
        coords.put("התחייה", new double[]{32.1743194, 34.9038858});
        coords.put("ויצמן 202", new double[]{32.1728760, 34.9185361});
        coords.put("דרך הפועל", new double[]{32.1822780, 34.9279890});
        return coords;
    }

    private String fetchUrl(String urlString) throws Exception {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(12000);
            connection.setReadTimeout(12000);
            connection.setRequestProperty("Accept", "application/json");

            int code = connection.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new Exception("שגיאת שרת עיריית כפר סבא (" + code + ")");
            }

            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }
            return sb.toString();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    public static double calculateDistanceMeters(
            double lat1,
            double lon1,
            double lat2,
            double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);

        double a = Math.sin(dLat / 2.0) * Math.sin(dLat / 2.0)
                + Math.cos(radLat1) * Math.cos(radLat2)
                * Math.sin(dLon / 2.0) * Math.sin(dLon / 2.0);
        double c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
        return EARTH_RADIUS_METERS * c;
    }

    public static String formatDistanceHebrew(double meters) {
        if (meters < 1000.0) {
            long rounded = Math.round(meters);
            return rounded + " מ׳";
        }
        double km = meters / 1000.0;
        return String.format(Locale.US, "%.1f ק״מ", km);
    }

    public static String formatWalkingEtaHebrew(double meters) {
        long minutes = Math.max(1L, Math.round(meters / WALKING_METERS_PER_MINUTE));
        if (minutes == 1L) {
            return "כדקת הליכה";
        }
        return "כ-" + minutes + " דקות הליכה";
    }

    public static String readJsonString(JSONObject obj, String key) {
        if (obj == null || key == null || obj.isNull(key)) {
            return "";
        }
        return cleanText(obj.optString(key, ""));
    }

    private static String cleanText(String value) {
        if (value == null) {
            return "";
        }
        return value.replace('\u00A0', ' ').trim();
    }
}
