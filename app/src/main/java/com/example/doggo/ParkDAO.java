package com.example.doggo;

import android.content.Context;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ParkDAO {

    public static final double DEFAULT_LAT = 32.1780;
    public static final double DEFAULT_LNG = 34.9076;

    private static final double EARTH_RADIUS = 6371000.0;
    private static final double WALK_SPEED = 80.0;

    private static final String DOG_PARKS_URL =
            "https://kfar-saba.datacity.org.il/api/3/action/datastore_search?resource_id=ab58d244-6ea7-4d90-80f5-134a53b575ec&limit=100";

    private static final String PARKS_GEO_URL =
            "https://kfar-saba.datacity.org.il/dataset/d654b5b2-b828-4da4-b940-3be535cf0d0d/resource/e4d19c99-08d9-48f2-b6ed-dfc1e7728ccd/download/data.geojson";

    private final RequestQueue queue;

    public ParkDAO(Context context) {
        queue = Volley.newRequestQueue(context.getApplicationContext());
    }

    private static final class GeoPoint {
        final String name;
        final String street;
        final String area;
        final double lat;
        final double lng;

        GeoPoint(String name, String street, String area, double lat, double lng) {
            this.name = name;
            this.street = street;
            this.area = area;
            this.lat = lat;
            this.lng = lng;
        }
    }

    public void getParks(double userLat, double userLng, DataCallback<List<Park>> callback) {
        StringRequest parksRequest = createUtf8GetRequest(
                DOG_PARKS_URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String dogParksJson) {
                        loadGeoPointsAndParse(dogParksJson, userLat, userLng, callback);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        int code = error.networkResponse != null ? error.networkResponse.statusCode : 0;
                        if (code > 0) {
                            callback.onError(new Exception("שגיאת שרת עיריית כפר סבא (" + code + ")"));
                        } else {
                            callback.onError(new Exception("שגיאת תקשורת מול שרת עיריית כפר סבא"));
                        }
                    }
                });
        queue.add(parksRequest);
    }

    private void loadGeoPointsAndParse(
            String dogParksJson,
            double userLat,
            double userLng,
            DataCallback<List<Park>> callback) {
        StringRequest geoRequest = createUtf8GetRequest(
                PARKS_GEO_URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String geoJson) {
                        List<GeoPoint> points = parseGeoPoints(geoJson);
                        finishParsing(dogParksJson, points, userLat, userLng, callback);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        finishParsing(dogParksJson, new ArrayList<>(), userLat, userLng, callback);
                    }
                });
        queue.add(geoRequest);
    }

    private StringRequest createUtf8GetRequest(
            String url,
            Response.Listener<String> listener,
            Response.ErrorListener errorListener) {
        StringRequest request = new StringRequest(
                com.android.volley.Request.Method.GET,
                url,
                listener,
                errorListener) {
            @Override
            protected Response<String> parseNetworkResponse(NetworkResponse response) {
                String utf8 = new String(response.data, StandardCharsets.UTF_8);
                return Response.success(utf8, HttpHeaderParser.parseCacheHeaders(response));
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(15000, 1, 1.0f));
        return request;
    }

    private void finishParsing(
            String dogParksJson,
            List<GeoPoint> points,
            double userLat,
            double userLng,
            DataCallback<List<Park>> callback) {
        try {
            List<Park> parks = parseParks(dogParksJson, points, userLat, userLng);
            callback.onSuccess(parks);
        } catch (Exception e) {
            callback.onError(e);
        }
    }

    private List<GeoPoint> parseGeoPoints(String geoJson) {
        List<GeoPoint> points = new ArrayList<>();
        try {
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
                points.add(new GeoPoint(
                        readString(props, "שם הגן"),
                        readString(props, "רחוב"),
                        readString(props, "שכונה"),
                        lat,
                        lng
                ));
            }
        } catch (Exception ignored) {
        }
        return points;
    }

    private List<Park> parseParks(
            String json,
            List<GeoPoint> points,
            double userLat,
            double userLng) throws Exception {
        JSONObject root = new JSONObject(json);
        if (!root.optBoolean("success", false)) {
            throw new Exception("שגיאה בקבלת נתוני גינות מעיריית כפר סבא");
        }
        JSONArray records = root.getJSONObject("result").getJSONArray("records");
        Map<String, double[]> fallback = buildFallbackCoordinates();
        List<Park> list = new ArrayList<>();

        for (int i = 0; i < records.length(); i++) {
            JSONObject rec = records.getJSONObject(i);
            String name = readString(rec, "שם");
            String address = readString(rec, "כתובת");
            String notes = readString(rec, "הערות");
            if (name.isEmpty()) {
                continue;
            }

            GeoPoint matched = matchGeoPoint(name, address, points);
            double[] overrideCoord = findFallback(name, address, fallback);
            double lat;
            double lng;
            String area = "כפר סבא";

            if (matched != null && overrideCoord == null) {
                lat = matched.lat;
                lng = matched.lng;
                if (!matched.area.isEmpty()) {
                    area = matched.area + ", כפר סבא";
                }
            } else if (overrideCoord != null) {
                lat = overrideCoord[0];
                lng = overrideCoord[1];
                if (matched != null && !matched.area.isEmpty()) {
                    area = matched.area + ", כפר סבא";
                }
            } else {
                lat = DEFAULT_LAT;
                lng = DEFAULT_LNG;
            }

            double meters = calculateDistance(userLat, userLng, lat, lng);
            list.add(new Park(
                    name,
                    address,
                    area,
                    formatDistance(meters),
                    formatWalkTime(meters),
                    notes.isEmpty() ? "גינת כלבים עירונית" : notes,
                    lat,
                    lng,
                    meters
            ));
        }

        Collections.sort(list, new Comparator<Park>() {
            @Override
            public int compare(Park a, Park b) {
                return Double.compare(a.getDistanceMeters(), b.getDistanceMeters());
            }
        });

        return list;
    }

    private GeoPoint matchGeoPoint(String name, String address, List<GeoPoint> points) {
        for (GeoPoint gp : points) {
            if (!gp.name.isEmpty() && (gp.name.contains(name) || name.contains(gp.name))) {
                return gp;
            }
        }
        for (GeoPoint gp : points) {
            if (!gp.street.isEmpty() && gp.street.length() >= 3 && address.contains(gp.street)) {
                return gp;
            }
        }
        return null;
    }

    private double[] findFallback(String name, String address, Map<String, double[]> map) {
        String text = name + " " + address;
        for (Map.Entry<String, double[]> entry : map.entrySet()) {
            if (text.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    private Map<String, double[]> buildFallbackCoordinates() {
        Map<String, double[]> map = new HashMap<>();
        map.put("עמק איילון", new double[]{32.1794015, 34.9312391});
        map.put("אנגל", new double[]{32.1970976, 34.8967970});
        map.put("דוד זהבי", new double[]{32.1854186, 34.8914694});
        map.put("עמק חרוד", new double[]{32.1794804, 34.9356157});
        map.put("התחייה", new double[]{32.1743194, 34.9038858});
        map.put("ויצמן 202", new double[]{32.1728760, 34.9185361});
        map.put("דרך הפועל", new double[]{32.1822780, 34.9279890});
        return map;
    }

    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2.0) * Math.sin(dLat / 2.0)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2.0) * Math.sin(dLon / 2.0);
        double c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
        return EARTH_RADIUS * c;
    }

    public static String formatDistance(double meters) {
        if (meters < 1000.0) {
            return Math.round(meters) + " מ׳";
        }
        return String.format(Locale.US, "%.1f ק״מ", meters / 1000.0);
    }

    public static String formatWalkTime(double meters) {
        long minutes = Math.max(1L, Math.round(meters / WALK_SPEED));
        if (minutes == 1L) {
            return "כדקת הליכה";
        }
        return "כ-" + minutes + " דקות הליכה";
    }

    public static String readString(JSONObject obj, String key) {
        if (obj == null || key == null || obj.isNull(key)) {
            return "";
        }
        return obj.optString(key, "").replace('\u00A0', ' ').trim();
    }
}
