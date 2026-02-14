package com.selfdriving;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CarFactAPI {
    private static final Random random = new Random();

    private static final List<String> FALLBACK_FACTS = new ArrayList<>();

    static {
        FALLBACK_FACTS.add("The first speeding ticket was issued in 1902 to a motorist going 45 mph.");
        FALLBACK_FACTS.add("The average car has over 30,000 parts.");
        FALLBACK_FACTS.add("The world's first traffic light was installed in London in 1868.");
        FALLBACK_FACTS.add("Volkswagen owns Bentley, Bugatti, Lamborghini, Audi, Ducati, and Porsche.");
        FALLBACK_FACTS.add("The 'new car smell' is actually composed of over 50 volatile organic compounds.");
        FALLBACK_FACTS.add("About 165,000 cars are produced every day worldwide.");
        FALLBACK_FACTS.add("The first car accident occurred in 1891 in Ohio.");
        FALLBACK_FACTS.add("95% of a car's lifetime is spent parked.");
        FALLBACK_FACTS.add("The airbag deploys at speeds up to 200 mph.");
        FALLBACK_FACTS.add("Russia has more than 30 million cars, but only 8 million garages.");
        FALLBACK_FACTS.add("The longest traffic jam lasted 12 days in Beijing, China (2010).");
        FALLBACK_FACTS.add("The fastest production car is the Bugatti Chiron Super Sport 300+, which can reach 304 mph.");
        FALLBACK_FACTS.add("Electric cars were invented before gasoline cars.");
        FALLBACK_FACTS.add("The average American spends about 38 hours per year stuck in traffic.");
        FALLBACK_FACTS.add("There are about 1.4 billion cars in use worldwide.");
    }

    public static String getRandomCarFact() {
        String fact = getFactFromAPI();

        if (fact != null && !fact.isEmpty()) {
            System.out.println(">>> Returning API fact: " + fact.substring(0, Math.min(50, fact.length())) + "...");
            return fact;
        }

        String fallbackFact = FALLBACK_FACTS.get(random.nextInt(FALLBACK_FACTS.size()));
        return fallbackFact;
    }

    private static String getFactFromAPI() {
        try {
            String apiUrl = "https://api.api-ninjas.com/v1/facts";
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("X-Api-Key", "api key");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            int responseCode = conn.getResponseCode();
            System.out.println("API Response Code: " + responseCode);

            if (responseCode == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                String json = response.toString();

                int factStart = json.indexOf("\"fact\":");

                if (factStart != -1) {
                    factStart = json.indexOf("\"", factStart + 7); // Skip "fact":
                    if (factStart != -1) {
                        factStart++;

                        int factEnd = factStart;
                        while (factEnd < json.length()) {
                            factEnd = json.indexOf("\"", factEnd);
                            if (factEnd == -1) break;

                            if (factEnd > 0 && json.charAt(factEnd - 1) == '\\') {
                                factEnd++;
                                continue;
                            }
                            break;
                        }


                        if (factEnd > factStart) {
                            String fact = json.substring(factStart, factEnd);
                            System.out.println("Raw extracted fact: " + fact);

                            fact = fact.replace("\\\"", "\"")
                                    .replace("\\\\", "\\")
                                    .replace("\\n", " ")
                                    .replace("\\r", " ")
                                    .replace("\\t", " ");

                            System.out.println("Final fact after unescaping: " + fact);
                            System.out.println("=== API Call Successful ===");
                            return fact;
                        } else {
                            System.out.println("ERROR: factEnd <= factStart");
                        }
                    } else {
                        System.out.println("ERROR: Could not find opening quote after 'fact:'");
                    }
                } else {
                    System.out.println("ERROR: Could not find '\"fact\":' in response");
                }
            } else {
                System.out.println("ERROR: Non-200 response code");
                BufferedReader errorReader = new BufferedReader(
                        new InputStreamReader(conn.getErrorStream())
                );
                StringBuilder errorResponse = new StringBuilder();
                String line;
                while ((line = errorReader.readLine()) != null) {
                    errorResponse.append(line);
                }
                errorReader.close();
                System.out.println("API Error Response: " + errorResponse.toString());
            }
        } catch (Exception e) {
            System.out.println("=== API Exception Occurred ===");
            System.out.println("Exception Type: " + e.getClass().getName());
            System.out.println("Exception Message: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("=== API Call Failed - Using Fallback ===");
        return null;
    }
}